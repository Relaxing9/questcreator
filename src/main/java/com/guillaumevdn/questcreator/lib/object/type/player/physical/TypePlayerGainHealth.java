package com.guillaumevdn.questcreator.lib.object.type.player.physical;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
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
public class TypePlayerGainHealth extends QuestObjectTypeEventGoalCustom<EntityRegainHealthEvent> {

	public TypePlayerGainHealth(String id) {
		super(id, CommonMats.DIAMOND_SWORD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().ENTITY_REGAIN_HEALTH);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("final_health", Need.optional(false), TextEditorQC.descriptionObjectTypePlayerGainHealthFinalHealth);
		object.addRegainReasonList("causes", Need.optional(), TextEditorQC.descriptionObjectTypePlayerGainHealthRegainCauses);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, EntityRegainHealthEvent event,
			Player eventPlayer) {
		List<RegainReason> causes = object.parseElementAsList("causes", RegainReason.class, call).orEmptyList();
		if (!causes.isEmpty() && !causes.contains(event.getRegainReason())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of gain causes " + causes + " but found " + event.getRegainReason());
			return false;
		}
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			EntityRegainHealthEvent event, Player eventPlayer) {
		if (object.directParseOrElse("final_health", call, false)) {
			if (eventPlayer.getHealth() >= progression.getDefault().getB()) {
				progression.completeDefault();
			}
		} else {
			progression.alterDefault(event.getAmount());
		}
	}

}
