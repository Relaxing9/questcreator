package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import org.bukkit.event.player.PlayerShearEntityEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerEntitiesShear extends AbstractTypePlayerEntities<PlayerShearEntityEvent> {

	public TypePlayerEntitiesShear(String id) {
		super(id, CommonMats.WHITE_WOOL, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_SHEAR_ENTITY, "getEntity");
	}

}
