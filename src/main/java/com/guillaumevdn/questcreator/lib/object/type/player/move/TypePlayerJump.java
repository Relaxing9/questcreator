package com.guillaumevdn.questcreator.lib.object.type.player.move;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.guillaumevdn.gcore.lib.compatibility.Version;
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
public class TypePlayerJump extends QuestObjectTypeEventGoalCustom<PlayerMoveEvent> {

	public TypePlayerJump(String id) {
		super(id, CommonMats.DIAMOND_BOOTS, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EventRegistry.inst().PLAYER_MOVE);
	}

	// ----- call
	private static final double BASE_HEIGHT = 1.25d;
	private static final double PER_BOOST_HEIGHT = BASE_HEIGHT / 2d;

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerMoveEvent event, Player eventPlayer) {
		if (eventPlayer.isOnGround() || eventPlayer.isFlying() || (Version.ATLEAST_1_9 && eventPlayer.isGliding())) {
			return false;
		}
		if (event.getTo().getY() - event.getFrom().getY() < 0.4d) {
			return false;
		}

		// has jump boost and is insufficient
		try {
			for (PotionEffect effect : eventPlayer.getActivePotionEffects()) {
				if (effect.getType().equals(PotionEffectType.JUMP)) {
					double canJump = BASE_HEIGHT + (effect.getAmplifier() + 1) * PER_BOOST_HEIGHT;
					if (event.getTo().getY() - event.getFrom().getY() < canJump) {
						return false;
					}
				}
			}
		} catch (Throwable ignored) {}

		// done
		return true;
	}

}
