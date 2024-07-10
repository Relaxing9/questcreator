package com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat;

import java.util.List;
import java.util.WeakHashMap;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.chat.JsonMessage;
import com.guillaumevdn.gcore.lib.chat.JsonMessage.JsonStringBuilder;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.time.TimeUnit;
import com.guillaumevdn.gcore.lib.tuple.Quadruple;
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
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeDivergeChat extends QuestObjectTypeEventGoalDefault<PlayerDivergeQuestChatEvent> {

	public TypeDivergeChat(String id) {
		super(id, CommonMats.PAPER, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_DIVERGE_QUEST_CHAT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementDivergenceChatList(object, "choices", Need.optional(), TextEditorQC.descriptionObjectTypeDivergeChatChoices));
		object.addDuration("repeat_delay", Need.optional(), 1, TimeUnit.MINUTE, TextEditorQC.descriptionObjectTypeDivergeChatRepeatDelay);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerDivergeQuestChatEvent event,
			Player eventPlayer) {
		/*
		 * if (ObjectUtils.instanceOf(call.getQuest(), FunctionalQuest.class)) {
		 * QuestCreator.inst().getMainLogger().error("object of type " + getId() +
		 * " isn't allowed in functional quests but it's present in model " + call.getQuest().getModelId());
		 * progression.completeDefault(); return false; }
		 */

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
		 * if (state.equals(DivergenceState.CHAT_UNAVAILABLE)) { WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, ()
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
			PlayerDivergeQuestChatEvent event, Player eventPlayer) {
		event.getDivergence().getConditions().takeIfNeededAndSupported(eventPlayer, call.getQuest(), call);
		progression.completeDefault();
	}

	@Override
	protected Goto getCustomGoto(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerDivergeQuestChatEvent event, Player eventPlayer) {
		return event.getDivergence().getGoto().parse(call).orNull();
	}

	@Override
	public String getCompletionExtra(ElementQuestObject object, QuestCall call) {
		PlayerDivergeQuestChatEvent event = ObjectUtils.castOrNull(((QuestCallBranchProgress) call).getEvent(), PlayerDivergeQuestChatEvent.class); // sometimes
																																					// null ;
																																					// #1814
		return event == null ? null : event.getDivergence().getId();
	}

	// ----- choices
	public RWWeakHashMap<ObjectProgression, Quadruple<String, AbstractQuest, Branch, AbstractElementQuestObject>> awaitingIds = new RWWeakHashMap<>(5, 1f);

	public void sendChoices(AbstractQuest quest, Branch branch, AbstractElementQuestObject objectElement, ObjectProgression progression) {
		// refresh choices
		BranchUtilsFlow.refreshDivergeChatGUIChoices(quest, branch, objectElement);

		// build id
		String id;
		if (awaitingIds.containsKey(progression)) {
			id = awaitingIds.get(progression).getA();
		} else {
			awaitingIds.put(progression, Quadruple.of(id = StringUtils.generateRandomAlphanumericString(10), quest, branch, objectElement));
		}
		WorkerQC.inst().logSpam(quest, null, null, () -> ">>>> sending choices for object " + branch.getBranchId() + "/" + branch.getObjectId() + ", id " + id);

		// parse
		String textSelect = TextQC.textDivergeSelect.parseLine(quest);
		String textCantSelect = TextQC.textDivergeCantSelect.parseLine(quest);
		String textCantSelectUnavailable = TextQC.textDivergeCantSelectUnavailable.parseLine(quest);
		ElementDivergenceChatList divergences = objectElement.getElementAs("choices", ElementDivergenceChatList.class);

		// get players to send choice to
		List<Player> players = quest.getOnlinePlayers();

		// send choices
		branch.getDivergeChoices().forEach((divergenceId, state) -> {
			ElementDivergenceChat divergence = divergences.getElement(divergenceId).orNull();
			if (divergence == null) {
				return;
			}

			// get text
			Text text;
			if (state.equals(DivergenceState.CHAT_UNAVAILABLE)) {
				text = divergence.getUnavailableText().parse(quest).orNull();
			} else if (state.equals(DivergenceState.CHAT_AVAILABLE_REDO)) {
				text = divergence.getRedoText().parse(quest).orElse(divergence.getText().parse(quest).orNull());
			} else {
				text = divergence.getText().parse(quest).orNull();
			}
			if (text == null) {
				return;
			}

			// send text
			List<String> lines = text.parseLines(quest);
			if (lines.size() == 1) {
				lines = StringUtils.splitLongText(lines, 60, part -> TextQC.textDivergeLineSplit.parseLine() + part);
				;
			}
			for (String part : lines) {
				for (Player player : players) {
					String hover = objectElement.actorMatch(player.getUniqueId(), quest)
							? (state.equals(DivergenceState.CHAT_UNAVAILABLE) ? textCantSelectUnavailable : textSelect)
							: textCantSelect;
					String command = player.equals(quest.getOnlineLeader()) ? "/qc div " + id + " " + divergence.getId() : null;
					sendClickable(player, part, hover, command);
				}
			}
		});
		lastSentChoice.put(quest, System.currentTimeMillis());
	}

	public int countCompletions(AbstractElementQuestObject objectElement, ElementDivergenceChat divergence, Branch branch, AbstractQuest quest) {
		UserQC user = UserQC.cachedOrNull(quest.getLeader());
		FunctionalQuest functional = ObjectUtils.castOrNull(quest, FunctionalQuest.class);

		return functional != null ? user.getFunctionalQuestCompletions(quest.getModelId())
				: (int) (quest.getPath().getFollowedPath()
						.streamResult(s -> s.filter(data -> data.getBranchId().equalsIgnoreCase(branch.getBranchId()))
								.filter(data -> data.getObjectId().equalsIgnoreCase(objectElement.getId()))
								.filter(data -> divergence.getId().equals(data.getExtraData())).count())
						+ (user == null ? 0
								: user.getQuestHistory().getElements(quest.getModelId(), null, -1L).stream()
										.filter(element -> element.containsFollowedPath(branch.getBranchId(), objectElement.getId(), divergence.getId()))
										.count()));
	}

	private void sendClickable(Player player, String text, String hover, String command) {
		QuestCreator.inst().operateSync(() -> {
			JsonMessage json = new JsonMessage();
			JsonStringBuilder comp = json.append(text).setHover(hover);
			if (command != null) {
				comp.setCommand(command);
			}
			comp.build();
			json.send(player);
		}, Throwable::printStackTrace);
	}

	private transient WeakHashMap<AbstractQuest, Long> lastSentChoice = new WeakHashMap<>(1);

	public long getLastSendChoice(AbstractQuest quest) {
		return lastSentChoice.getOrDefault(quest, 0L);
	}

}
