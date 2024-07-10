package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityBreedEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.integration.wildstacker.WildStackerUtils;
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
public class TypePlayerEntitiesBreed extends AbstractTypePlayerEntities<EntityBreedEvent> {

	public TypePlayerEntitiesBreed(String id) {
		super(id, CommonMats.WHITE_WOOL, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().ENTITY_BREED, "getEntity");
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			EntityBreedEvent event, Player eventPlayer) {
		progressMatchingEntity(object, call, progression, event, eventPlayer, WildStackerUtils.getEntityAmount(event.getEntity()));
	}

}
