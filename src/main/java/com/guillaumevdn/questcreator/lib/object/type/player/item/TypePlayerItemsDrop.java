package com.guillaumevdn.questcreator.lib.object.type.player.item;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerItemsDrop extends AbstractTypePlayerItems<PlayerDropItemEvent> {

	public TypePlayerItemsDrop(String id) {
		super(id, CommonMats.APPLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_DROP_ITEM, true, "getItemDrop", "getItemStack");
	}

	// ----- match
	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerDropItemEvent event, Player eventPlayer) {
		return event.getItemDrop().getLocation();
	}

	// ----- call
	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerDropItemEvent event, Player eventPlayer) {
		if (event.isCancelled()) {
			ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
		} else {
			if (item.getAmount() > amount) {
				item.setAmount(item.getAmount() - amount);
				event.getItemDrop().setItemStack(item);
			} else {
				event.getItemDrop().remove();
			}
		}
	}

}
