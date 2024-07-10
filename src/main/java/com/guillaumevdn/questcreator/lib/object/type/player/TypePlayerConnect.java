package com.guillaumevdn.questcreator.lib.object.type.player;

import org.bukkit.event.player.PlayerJoinEvent;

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
public class TypePlayerConnect extends QuestObjectTypeEventGoalCustom<PlayerJoinEvent> {

	public TypePlayerConnect(String id) {
		super(id, CommonMats.IRON_DOOR, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_JOIN);
	}

}
