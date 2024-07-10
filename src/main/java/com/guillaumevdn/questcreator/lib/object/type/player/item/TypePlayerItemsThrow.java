package com.guillaumevdn.questcreator.lib.object.type.player.item;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.event.PlayerItemThrowEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerItemsThrow extends AbstractTypePlayerItems<PlayerItemThrowEvent> {

	public TypePlayerItemsThrow(String id) {
		super(id, CommonMats.POTION, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_ITEM_THROW, false, "getItem");
	}

	// ----- call
	@Override
	protected void takeItem(ItemStack item, int amount, PlayerItemThrowEvent event, Player eventPlayer) {
		event.setCancelled(true);
	}

}
