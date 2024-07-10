package com.guillaumevdn.questcreator.integration.legacy_npc.object;

import java.util.List;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.legacy_npc.NPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.legacy_npc.PlayerInteractedNPCEvent;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.legacy_npc.IntegrationInstanceLegacyNPCs;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.element.container.ActiveDialog;
import com.guillaumevdn.questcreator.lib.element.container.ElementDialogReset;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerLegacyNPCDialog extends QuestObjectTypeEventGoalCustom<PlayerInteractedNPCEvent> {

	public TypePlayerLegacyNPCDialog(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				IntegrationInstanceLegacyNPCs.EVENT_INTERACT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addInteger("npc", Need.required(), 1, new TextElement(CollectionUtils.asList("§7The NPC id")));
		object.addStringList("messages", Need.required(), TextEditorQC.descriptionIntegrationCitizensDialogMessages);
		object.add(new ElementDialogReset(object, "reset", Need.optional(), true, TextEditorQC.descriptionIntegrationCitizensDialogReset));
		object.addBoolean("complete_journal_entry_messages", Need.optional(false), TextEditorQC.descriptionObjectTypeCitizensDialogCompleteJournalEntryMessage);
	}

	// ----- call
	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		ObjectProgression progression = new ObjectProgression(object.parseElementAsList("messages", String.class, quest).orEmptyList().size()); // not + 1 here
																																				// because the
																																				// last message
																																				// is sent and
																																				// then we goto
																																				// next object
		progression.getDefault().setA(-1d); // start at index -1 so we can do ++index
		return progression;
	}

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerInteractedNPCEvent event,
			Player eventPlayer) {
		Integer npcId = object.directParseOrNull("npc", call);
		if (npcId != null && event.getNPC().getId() != npcId) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected npc " + npcId + " but found " + event.getNPC().getId() + " (" + event.getNPC().getName() + ")");
			return false;
		}
		return true;
	}

	public RWWeakHashMap<ObjectProgression, ActiveDialog> current = new RWWeakHashMap<>(5, 1f);

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerInteractedNPCEvent event, Player eventPlayer) {
		// no more messages for some reason
		List<String> messages = object.parseElementAsList("messages", String.class, call).orEmptyList();
		if (progression.getDefault().getA() + 1d >= messages.size()) {
			progression.completeDefault();
			return;
		}
		// set or update active dialog
		ActiveDialog dialog = current.get(progression);
		if (dialog == null) {
			Integer npcId = object.directParseOrNull("npc", call);
			Supplier<Location> locationSupplier = () -> {
				NPC npc = npcId == null ? null : NPCManager.inst().getNpc(eventPlayer, npcId);
				return npc == null || !npc.isSpawned() ? null : npc.getLocation();
			};
			current.put(progression, dialog = new ActiveDialog(call.getQuest(), call.getBranch(), object, object.getElementAs("reset"), locationSupplier));
		} else {
			dialog.setLastClicked(System.currentTimeMillis());
		}
		// send next message
		progression.alterDefault(1d);
		String message = call.getQuest().parse(messages.get(progression.getDefault().getA().intValue()));
		PlayerUtils.sendMessage(object.getMatchingActorsOnline(call.getQuest(), call.getBranch()), message);
		// if we're done, remove from current dialog ! otherwise, if there's something like reset_goto or reset_distance, the
		// dialog will reset even though we're done with this object
		if (progression.isComplete()) {
			current.remove(progression);
		}
	}

	// ----- gps
	@Override
	protected Location findGPSCompassLocationIfNoPosition(ElementQuestObject object, Player player, Replacer replacer) {
		Integer npcId = object.directParseOrNull("npc", replacer);
		NPC npc = NPCManager.inst().getNpc(replacer.getReplacerData().getPlayer() != null ? replacer.getReplacerData().getPlayer() : player, npcId);
		return npc == null ? null : npc.getLocation();
	}

	// ----- detail
	@Override
	public boolean isNoDetail(Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		return true;
	}

}
