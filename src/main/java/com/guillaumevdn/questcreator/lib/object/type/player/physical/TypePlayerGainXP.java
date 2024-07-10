package com.guillaumevdn.questcreator.lib.object.type.player.physical;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerExpChangeEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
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
public class TypePlayerGainXP extends QuestObjectTypeEventGoalCustom<PlayerExpChangeEvent> {

	public TypePlayerGainXP(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_EXP_CHANGE);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("final_xp", Need.optional(false), TextEditorQC.descriptionObjectTypePlayerGainXPFinalXP);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerExpChangeEvent event, Player eventPlayer) {
		if (object.directParseOrElse("final_xp", call, false)) {
			if (eventPlayer.getTotalExperience() >= progression.getDefault().getB()) {
				progression.completeDefault();
			}
		} else {
			progression.alterDefault(event.getAmount());
		}
	}

}
