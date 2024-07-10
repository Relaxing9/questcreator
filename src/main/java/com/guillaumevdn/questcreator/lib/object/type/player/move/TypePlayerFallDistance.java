package com.guillaumevdn.questcreator.lib.object.type.player.move;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.ObjectTypeDistance;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerFallDistance extends QuestObjectTypeEventGoalCustom<PlayerMoveEvent> implements ObjectTypeDistance {

	public TypePlayerFallDistance(String id) {
		super(id, CommonMats.DIAMOND_BOOTS, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_MOVE);
	}

	// ----- elements
	@Override
	protected double minValueGenericGoal() {
		return 0.01d;
	}

	@Override
	public double getRemainingDistance(Quest quest, Branch branch, ElementQuestObject object, RWDoublePair progression, List<UUID> players,
			List<Player> playersOnline) {
		return progression.getB() - progression.getA();
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerMoveEvent event,
			Player eventPlayer) {
		if (eventPlayer.isOnGround() || eventPlayer.getVehicle() != null || eventPlayer.isFlying() || (Version.ATLEAST_1_9 && eventPlayer.isGliding())) {
			return false;
		}
		double offy = event.getFrom().getY() - event.getTo().getY();
		if (offy < 0.4d) {
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerMoveEvent event, Player eventPlayer) {
		progression.alterDefault(event.getFrom().getY() - event.getTo().getY());
	}

}
