package com.guillaumevdn.questcreator.lib.object.type.player.move;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityToggleGlideEvent;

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
public class TypePlayerElytraLand extends QuestObjectTypeEventGoalCustom<EntityToggleGlideEvent> {

	public TypePlayerElytraLand(String id) {
		super(id, CommonMats.ELYTRA, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().ENTITY_TOGGLE_GLIDE);
	}

	// ----- elements
	@Override
	protected double minValueGenericGoal() {
		return 0.01d;
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, EntityToggleGlideEvent event,
			Player eventPlayer) {
		return !event.isGliding() && !eventPlayer.isFlying() && eventPlayer.isOnGround();
	}

}
