package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.event.PlayerCraftedItemsEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerItemsCraft extends AbstractTypePlayerItems<PlayerCraftedItemsEvent> {

	public TypePlayerItemsCraft(String id) {
		super(id, CommonMats.DIAMOND_PICKAXE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_CRAFTED_ITEMS, false);
	}

	// ----- call
	@Override
	protected List<ItemStack> findItemsToMatch(PlayerCraftedItemsEvent event) {
		return CollectionUtils.asList(event.getCrafted().values());
	}

	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerCraftedItemsEvent event, Player eventPlayer) {
		ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
	}

}
