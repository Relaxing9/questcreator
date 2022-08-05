package com.guillaumevdn.questcreator.integration.phatloots.object;

import com.codisimus.plugins.phatloots.events.PlayerLootEvent;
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
public class TypePlayerPhatLootsLoot extends QuestObjectTypeEventGoalCustom<PlayerLootEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(PlayerLootEvent.class, "getLooter");

	public TypePlayerPhatLootsLoot(String id) {
		super(id, CommonMats.CHEST, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

}
