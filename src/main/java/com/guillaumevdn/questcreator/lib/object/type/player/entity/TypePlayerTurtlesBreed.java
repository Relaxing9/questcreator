package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.event.TurtlesBreedEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerTurtlesBreed extends AbstractTypePlayerEntities<TurtlesBreedEvent> {

	public TypePlayerTurtlesBreed(String id) {
		super(id, CommonMats.WHITE_WOOL, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().TURTLES_BREED, "getParent2");
	}

}
