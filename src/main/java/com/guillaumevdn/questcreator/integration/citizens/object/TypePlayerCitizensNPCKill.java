package com.guillaumevdn.questcreator.integration.citizens.object;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.integration.citizens.element.ElementCitizensNPC;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

import net.citizensnpcs.api.event.NPCDeathEvent;
import net.citizensnpcs.api.npc.NPC;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerCitizensNPCKill extends QuestObjectTypeEventGoalCustom<NPCDeathEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(NPCDeathEvent.class, "getNPC", "getEntity", "getKiller");

	public TypePlayerCitizensNPCKill(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementCitizensNPC(object, "npc", Need.optional(), TextEditorQC.descriptionIntegrationCitizensNPC));
		object.addStringList("npc_names", Need.optional(), TextEditorQC.descriptionIntegrationCitizensNPCNames);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, NPCDeathEvent event,
			Player eventPlayer) {
		// npc match
		NPC npc = object.directParseOrNull("npc", call);
		if (npc != null && event.getNPC().getId() != npc.getId()) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected npc " + npc.getId() + " (" + npc.getName() + ") but found "
					+ event.getNPC().getId() + " (" + event.getNPC().getName() + ")");
			return false;
		}
		// npc match : by name
		List<String> npcNames = npc != null ? null : object.directParseOrNull("npc_names", call);
		if (npcNames != null && !npcNames.stream().anyMatch(n -> n.equals(event.getNPC().getFullName()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of names " + npcNames + " for NPC but found '" + event.getNPC().getFullName() + "'");
			return false;
		}
		return true;
	}

	// ----- gps
	@Override
	protected Location findGPSCompassLocationIfNoPosition(ElementQuestObject object, Player player, Replacer replacer) {
		NPC npc = object.directParseOrNull("npc", replacer);
		return com.guillaumevdn.gcore.integration.citizens.IntegrationInstanceCitizens.getNPCLocation(npc);
	}

}
