package com.guillaumevdn.questcreator.lib.object.type.player.move;

import org.bukkit.event.entity.HorseJumpEvent;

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
public class TypePlayerHorseJump extends QuestObjectTypeEventGoalCustom<HorseJumpEvent> {

	public TypePlayerHorseJump(String id) {
		super(id, CommonMats.SADDLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().HORSE_JUMP);
	}

}
