package com.guillaumevdn.questcreator.lib.object.type.player.item;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerItemsConsume extends AbstractTypePlayerItems<PlayerItemConsumeEvent> {

	public TypePlayerItemsConsume(String id) {
		super(id, CommonMats.APPLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_ITEM_CONSUME, true, "getItem");
	}

	// ----- call
	@Override
	protected Integer forceAmount(PlayerItemConsumeEvent event) {
		return 1; // we can only consume one item at the same time
	}

	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerItemConsumeEvent event, Player eventPlayer) {
		if (event.isCancelled()) { // if not consumed, take it
			ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
		}
	}

}
