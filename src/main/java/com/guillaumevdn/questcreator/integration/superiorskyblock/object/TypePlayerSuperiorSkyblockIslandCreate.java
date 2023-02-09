package com.guillaumevdn.questcreator.integration.superiorskyblock.object;

import com.bgsoftware.superiorskyblock.api.events.IslandCreateEvent;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerSuperiorSkyblockIslandCreate extends QuestObjectTypeEventGoalCustom<IslandCreateEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(IslandCreateEvent.class, "getPlayer", "asPlayer");

	public TypePlayerSuperiorSkyblockIslandCreate(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

}
