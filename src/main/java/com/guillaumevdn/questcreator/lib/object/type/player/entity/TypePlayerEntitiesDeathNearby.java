package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.event.EntityDeathNearPlayerEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerEntitiesDeathNearby extends AbstractTypePlayerEntities<EntityDeathNearPlayerEvent> {

	public TypePlayerEntitiesDeathNearby(String id) {
		super(id, CommonMats.DIAMOND_SWORD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().ENTITY_DEATH_NEARBY, "getEntity");
	}

	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addDouble("max_distance", Need.optional(16d), TextEditorQC.descriptionObjectTypePlayerEntitiesDeathNearbyMaxDistance);
	}

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, EntityDeathNearPlayerEvent event,
			Player eventPlayer) {
		// too far away
		double distance = object.directParseOrElse("max_distance", call, 16d);
		double dist = eventPlayer.getLocation().distance(event.getDeathEvent().getEntity().getLocation());
		if (dist > distance) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> mob is too far away, " + NumberUtils.round(dist, 2) + " > " + distance);
			return false;
		}
		return super.match(object, call, progression, event, eventPlayer);
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			EntityDeathNearPlayerEvent event, Player eventPlayer) {
		progressMatchingEntity(object, call, progression, event, eventPlayer, 1);
	}

}
