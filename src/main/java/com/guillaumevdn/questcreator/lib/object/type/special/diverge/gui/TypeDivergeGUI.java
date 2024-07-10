package com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui;

import java.util.List;
import java.util.WeakHashMap;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.TimeUnit;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.BranchUtilsFlow;
import com.guillaumevdn.questcreator.lib.condition.element.ConditionsCheckResult;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalDefault;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.DivergenceState;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeDivergeGUI extends QuestObjectTypeEventGoalDefault<PlayerDivergeQuestGUIEvent> {

	public TypeDivergeGUI(String id) {
		super(id, CommonMats.ENDER_CHEST, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_DIVERGE_QUEST_GUI);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementDivergenceGUIList(object, "choices", Need.optional(), TextEditorQC.descriptionObjectTypeDivergeGUIChoices));
		object.addDuration("reopen_delay", Need.optional(), 1, TimeUnit.MINUTE, TextEditorQC.descriptionObjectTypeDivergeGUIReopenDelay);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerDivergeQuestGUIEvent event,
			Player eventPlayer) {
		if (ObjectUtils.instanceOf(call.getQuest(), FunctionalQuest.class)) {
			QuestCreator.inst().getMainLogger()
					.error("object of type " + getId() + " isn't allowed in functional quests but it's present in model " + call.getQuest().getModelId());
			progression.completeDefault();
			return false;
		}
		if (!event.getQuest().equals(call.getQuest())) {
			return false;
		}
		DivergenceState state = call.getBranch().getDivergeChoices().get(event.getDivergence().getId());
		if (state == null) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected one of divergence choice "
					+ call.getBranch().getDivergeChoices().copyKeys() + " but found " + event.getDivergence().getId());
			return false;
		}
		/*
		 * if (state.equals(DivergenceState.GUI_UNAVAILABLE)) { WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, ()
		 * -> ">>>> divergence state is " + state); return false; }
		 */
		ConditionsCheckResult result = event.getDivergence().getConditions().match(eventPlayer, call.getQuest(), call, true);
		if (!result.isValid()) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> conditions don't match : " + result.getAtFault() + ", " + result.getErrors());
			result.getErrors().forEach(text -> text.send(eventPlayer));
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerDivergeQuestGUIEvent event, Player eventPlayer) {
		event.getDivergence().getConditions().takeIfNeededAndSupported(eventPlayer, call.getQuest(), call);
		progression.completeDefault();
		Pair<DivergeGUI, DivergeGUI> guis = guiCache.remove(progression);
		if (guis != null) {
			guis.getA().deactivate(true);
			if (guis.getB() != null)
				guis.getB().deactivate(true);
		}
	}

	@Override
	protected Goto getCustomGoto(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerDivergeQuestGUIEvent event, Player eventPlayer) {
		return event.getDivergence().getGoto().parse(call).orNull();
	}

	@Override
	public String getCompletionExtra(ElementQuestObject object, QuestCall call) {
		return ((PlayerDivergeQuestGUIEvent) ((QuestCallBranchProgress) call).getEvent()).getDivergence().getId();
	}

	// ----- choices
	private RWWeakHashMap<ObjectProgression, Pair<DivergeGUI, DivergeGUI>> guiCache = new RWWeakHashMap<>(1, 1f);

	public void openChoiceSelector(Quest quest, Branch branch, ElementQuestObject objectElement) {
		// refresh choices
		BranchUtilsFlow.refreshDivergeChatGUIChoices(quest, branch, objectElement);
		// build GUIs if needed
		ObjectProgression progression = branch.getObjectProgression(objectElement.getId());
		Pair<DivergeGUI, DivergeGUI> guis = guiCache.get(progression);
		if (guis == null) {
			Replacer replacer = quest;
			String textSelect = TextQC.textDivergeSelect.parseLine(quest);
			String textCantSelect = TextQC.textDivergeCantSelect.parseLine(quest);
			String textCantSelectUnavailable = TextQC.textDivergeCantSelectUnavailable.parseLine(quest);
			ElementDivergenceGUIList divergences = objectElement.getElementAs("choices", ElementDivergenceGUIList.class);
			// get players to open the GUI for
			List<Player> players = quest.getOnlinePlayers();
			// build GUI(s)
			DivergeGUI selectGUI = new DivergeGUI(quest);
			DivergeGUI cantSelectGUI = players.stream().allMatch(player -> objectElement.actorMatch(player.getUniqueId(), quest)) ? null
					: new DivergeGUI(quest);
			selectGUI.refill(); // fill GUI so extra contents are loaded
			if (cantSelectGUI != null)
				cantSelectGUI.refill(); // fill GUI so extra contents are loaded
			branch.getDivergeChoices().forEach((divergenceId, state) -> {
				ElementDivergenceGUI divergence = divergences.getElement(divergenceId).orNull();
				if (divergence == null) {
					return;
				}
				// get item
				ItemStack item;
				if (state.equals(DivergenceState.GUI_UNAVAILABLE)) {
					item = divergence.getUnavailableItem().parse(replacer).orNull();
				} else if (state.equals(DivergenceState.GUI_AVAILABLE_REDO)) {
					item = divergence.getRedoItem().parse(replacer).orElse(divergence.getItem().parse(replacer).orNull());
				} else {
					item = divergence.getItem().parse(replacer).orNull();
				}
				if (item == null) {
					return;
				}
				// add control text if not empty
				String text = state.equals(DivergenceState.CHAT_UNAVAILABLE) ? textCantSelectUnavailable : textSelect;
				if (!text.trim().isEmpty()) {
					item = ItemUtils.addToLore(item.clone(), CollectionUtils.asList("§r", text));
				}
				// add to select GUI
				int slot = divergence.getSlot().parse(quest).orElse(-1);
				selectGUI.setRegularItem(new GUIItem("choice_" + divergenceId, slot, item, call -> {
					Bukkit.getPluginManager().callEvent(new PlayerDivergeQuestGUIEvent(call.getClicker(), quest, branch, objectElement, divergence));
				}));
				// add to can't select GUI
				if (cantSelectGUI != null) {
					cantSelectGUI.setRegularItem(
							new GUIItem("choice_" + divergenceId, slot, ItemUtils.addToLore(item.clone(), CollectionUtils.asList("§r", textCantSelect))));
				}
			});
			guiCache.put(progression, guis = Pair.of(selectGUI, cantSelectGUI));
		}
		// open
		for (Player player : quest.getOnlinePlayers()) {
			(objectElement.actorMatch(player.getUniqueId(), quest) ? guis.getA() : guis.getB()).openFor(player, null);
		}
		lastOpenedGUI.put(quest, System.currentTimeMillis());
	}

	public int countCompletions(AbstractElementQuestObject objectElement, ElementDivergenceGUI divergence, Branch branch, Quest quest) {
		return (int) (quest.getPath().getFollowedPath()
				.streamResult(s -> s.filter(data -> data.getBranchId().equalsIgnoreCase(branch.getBranchId())
						&& data.getObjectId().equalsIgnoreCase(objectElement.getId()) && divergence.getId().equals(data.getExtraData())).count())
				+ UserQC.cachedOrNull(quest.getLeader()).getQuestHistory().getElements(quest.getModelId(), null, -1L).stream()
						.filter(element -> element.containsFollowedPath(branch.getBranchId(), objectElement.getId(), divergence.getId())).count());
	}

	private transient WeakHashMap<Quest, Long> lastOpenedGUI = new WeakHashMap<>(1);

	public long getLastOpenedGUI(Quest quest) {
		return lastOpenedGUI.getOrDefault(quest, 0L);
	}

}
