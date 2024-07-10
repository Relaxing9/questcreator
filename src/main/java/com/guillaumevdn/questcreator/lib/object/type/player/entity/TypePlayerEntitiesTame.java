package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import org.bukkit.event.entity.EntityTameEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerEntitiesTame extends AbstractTypePlayerEntities<EntityTameEvent> {

	public TypePlayerEntitiesTame(String id) {
		super(id, CommonMats.WHITE_WOOL, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().ENTITY_TAME, "getEntity");
	}

}
