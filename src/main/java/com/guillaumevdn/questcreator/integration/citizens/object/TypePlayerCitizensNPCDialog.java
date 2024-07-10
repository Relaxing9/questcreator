package com.guillaumevdn.questcreator.integration.citizens.object;

import java.util.List;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.integration.citizens.element.ElementCitizensNPC;
import com.guillaumevdn.gcore.integration.citizens.event.NPCBothClickEvent;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.citizens.IntegrationInstanceCitizens;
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

import net.citizensnpcs.api.npc.NPC;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerCitizensNPCDialog extends QuestObjectTypeEventGoalCustom<NPCBothClickEvent> {

	public TypePlayerCitizensNPCDialog(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				IntegrationInstanceCitizens.EVENT_CLICK);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementCitizensNPC(object, "npc", Need.required(), TextEditorQC.descriptionIntegrationCitizensNPC));
		object.addStringList("messages", Need.required(), TextEditorQC.descriptionIntegrationCitizensDialogMessages);
		object.add(new ElementDialogReset(object, "reset", Need.optional(), true, TextEditorQC.descriptionIntegrationCitizensDialogReset));
		object.addBoolean("complete_journal_entry_messages", Need.optional(false), TextEditorQC.descriptionObjectTypeCitizensDialogCompleteJournalEntryMessage);
		object.addPhysicalClickTypeList("click_types", Need.optional(CollectionUtils.asList(PhysicalClickType.RIGHT_CLICK)),
				TextEditorQC.descriptionIntegrationCitizensClickTypes);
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
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, NPCBothClickEvent event,
			Player eventPlayer) {
		// npc match
		NPC npc = object.directParseOrNull("npc", call);
		if (npc == null) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> invalid npc");
			return false;
		}
		if (npc != null && event.getNPC().getId() != npc.getId()) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected npc " + npc.getId() + " (" + npc.getName() + ") but found "
					+ event.getNPC().getId() + " (" + event.getNPC().getName() + ")");
			return false;
		}
		// click match
		List<PhysicalClickType> clicks = object.directParseOrNull("click_types", call);
		if (clicks != null && !clicks.isEmpty() && !clicks.contains(event.getClick())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of clicks " + clicks + " for NPC but found '" + event.getClick() + "'");
			return false;
		}
		return true;
	}

	public RWWeakHashMap<ObjectProgression, ActiveDialog> current = new RWWeakHashMap<>(5, 1f);

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			NPCBothClickEvent event, Player eventPlayer) {
		// no more messages for some reason
		List<String> messages = object.parseElementAsList("messages", String.class, call).orEmptyList();
		if (progression.getDefault().getA() + 1d >= messages.size()) {
			progression.completeDefault();
			return;
		}
		// set or update active dialog
		ActiveDialog dialog = current.get(progression);
		if (dialog == null) {
			ElementDialogReset reset = object.getElementAs("reset");
			NPC npc = object.directParseOrNull("npc", call);
			Supplier<Location> locationSupplier = () -> {
				return npc.isSpawned() ? npc.getEntity().getLocation() : null;
			};
			current.put(progression, dialog = new ActiveDialog(call.getQuest(), call.getBranch(), object, reset, locationSupplier));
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
		NPC npc = object.directParseOrNull("npc", replacer);
		return com.guillaumevdn.gcore.integration.citizens.IntegrationInstanceCitizens.getNPCLocation(npc);
	}

	// ----- detail
	@Override
	public boolean isNoDetail(Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		return true;
	}

}
