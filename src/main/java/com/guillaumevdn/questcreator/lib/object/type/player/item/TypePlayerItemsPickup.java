package com.guillaumevdn.questcreator.lib.object.type.player.item;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.integration.wildstacker.WildStackerUtils;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerItemsPickup extends AbstractTypePlayerItems<PlayerPickupItemEvent> {

	public TypePlayerItemsPickup(String id) {
		super(id, CommonMats.APPLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_PICKUP_ITEM, false, "getItem", "getItemStack");
	}

	// ----- match
	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerPickupItemEvent event, Player eventPlayer) {
		return event.getItem().getLocation();
	}

	@Override
	protected Integer forceAmount(PlayerPickupItemEvent event) {
		return WildStackerUtils.getItemAmount(event.getItem());
	}

	// ----- call
	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerPickupItemEvent event, Player eventPlayer) {
		if (event.isCancelled()) {
			if (item.getAmount() > amount) {
				item.setAmount(item.getAmount() - amount);
				event.getItem().setItemStack(item);
			} else {
				event.getItem().remove();
			}
		} else {
			ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
		}
	}

}
