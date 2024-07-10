package com.guillaumevdn.questcreator.lib.object.type.player.move;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerMove extends QuestObjectTypeEventGoalCustom<PlayerMoveEvent> {

	public TypePlayerMove(String id) {
		super(id, CommonMats.DIAMOND_BOOTS, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_MOVE);
	}

	// ----- elements
	protected double minValueGenericGoal() {
		return 0.01d;
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerMoveEvent event,
			Player eventPlayer) {
		if (!event.getFrom().getWorld().equals(event.getTo().getWorld())) {
			return false;
		}
		if (event.getFrom().distance(event.getTo()) < 0.01d) {
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerMoveEvent event, Player eventPlayer) {
		progression.alterDefault(event.getFrom().distance(event.getTo()));
	}

}
