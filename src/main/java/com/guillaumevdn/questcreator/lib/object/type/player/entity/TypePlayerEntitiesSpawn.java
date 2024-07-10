package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.event.PlayerSpawnedEntityEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerEntitiesSpawn extends AbstractTypePlayerEntities<PlayerSpawnedEntityEvent> {

	public TypePlayerEntitiesSpawn(String id) {
		super(id, CommonMats.GUNPOWDER, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_SPAWNED_ENTITY, "getEntity");
	}

}
