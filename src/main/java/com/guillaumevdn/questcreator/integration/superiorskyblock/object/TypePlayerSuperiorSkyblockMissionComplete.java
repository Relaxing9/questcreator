package com.guillaumevdn.questcreator.integration.superiorskyblock.object;

import org.bukkit.entity.Player;

import com.bgsoftware.superiorskyblock.api.events.MissionCompleteEvent;
import com.bgsoftware.superiorskyblock.api.missions.Mission;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.superiorskyblock.event.ElementSuperiorSkyblockMission;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerSuperiorSkyblockMissionComplete extends QuestObjectTypeEventGoalCustom<MissionCompleteEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(MissionCompleteEvent.class, "getPlayer", "asPlayer");

	public TypePlayerSuperiorSkyblockMissionComplete(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementSuperiorSkyblockMission(object, "mission", Need.optional(), TextEditorQC.descriptionIntegrationSuperiorSkyblockMission));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, MissionCompleteEvent event,
			Player eventPlayer) {
		Mission mission = object.directParseOrNull("mission", call);
		if (mission != null && !event.getMission().getName().equals(mission.getName())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected mission " + mission.getName() + " but found " + event.getMission().getName());
			return false;
		}
		return true;
	}

}
