package com.guillaumevdn.questcreator.integration.legacy_npc.object;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.legacy_npc.NPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCInteraction;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.legacy_npc.PlayerInteractedNPCEvent;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.legacy_npc.IntegrationInstanceLegacyNPCs;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerLegacyNPCInteract extends QuestObjectTypeEventGoalCustom<PlayerInteractedNPCEvent> {

	public TypePlayerLegacyNPCInteract(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				IntegrationInstanceLegacyNPCs.EVENT_INTERACT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addInteger("npc", Need.optional(), 1, new TextElement(CollectionUtils.asList("§7The NPC id")));
		object.addStringList("npc_names", Need.optional(), new TextElement(CollectionUtils.asList("§7The NPC names")));
		object.addPhysicalClickTypeList("click_types", Need.optional(CollectionUtils.asList(PhysicalClickType.RIGHT_CLICK)),
				TextEditorQC.descriptionIntegrationCitizensClickTypes);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerInteractedNPCEvent event,
			Player eventPlayer) {
		// npc match : by id
		Integer npcId = object.directParseOrNull("npc", call);
		if (npcId != null && event.getNPC().getId() != npcId) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected npc " + npcId + " but found " + event.getNPC().getId() + " (" + event.getNPC().getName() + ")");
			return false;
		}
		// npc match : by name
		List<String> npcNames = npcId != null ? null : object.directParseOrNull("npc_names", call);
		if (npcNames != null && !npcNames.stream().anyMatch(n -> n.equals(event.getNPC().getName()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of names " + npcNames + " for NPC but found '" + event.getNPC().getName() + "'");
			return false;
		}
		// click match
		List<NPCInteraction> interactions = object.directParseOrElse("click_types", call, new ArrayList<PhysicalClickType>()).stream()
				.map(type -> NPCInteraction.fromPhysicalClickType(type)).filter(inter -> inter != null).collect(Collectors.toList());
		if (interactions != null && !interactions.isEmpty() && !interactions.contains(event.getInteraction())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of interactions " + interactions + " for NPC but found '" + event.getInteraction() + "'");
			return false;
		}
		return true;
	}

	// ----- gps
	@Override
	protected Location findGPSCompassLocationIfNoPosition(ElementQuestObject object, Player player, Replacer replacer) {
		Integer npcId = object.directParseOrNull("npc", replacer);
		NPC npc = NPCManager.inst().getNpc(replacer.getReplacerData().getPlayer() != null ? replacer.getReplacerData().getPlayer() : player, npcId);
		return npc == null ? null : npc.getLocation();
	}

}
