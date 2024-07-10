package com.guillaumevdn.questcreator.lib.object.type.player.block;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStatePlaceEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerBlocksPlace extends AbstractTypePlayerBlocks<BlockStatePlaceEvent> {

	public TypePlayerBlocksPlace(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_PLACE, "getBlock");
	}

}
