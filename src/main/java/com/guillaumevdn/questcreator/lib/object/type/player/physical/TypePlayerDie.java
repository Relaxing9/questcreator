package com.guillaumevdn.questcreator.lib.object.type.player.physical;

import org.bukkit.event.entity.EntityDeathEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerDie extends QuestObjectTypeEventGoalCustom<EntityDeathEvent> {

	public TypePlayerDie(String id) {
		super(id, CommonMats.RED_BED, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_DEATH);
	}

}
