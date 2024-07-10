package com.guillaumevdn.questcreator.lib.object.type.player.item;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.lib.event.PlayerItemEnchantEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerItemsEnchant extends AbstractTypePlayerItems<PlayerItemEnchantEvent> {

	public TypePlayerItemsEnchant(String id) {
		super(id, CommonMats.APPLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().ENCHANT_ITEM, true, "getResult");
	}

	// ----- location
	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerItemEnchantEvent event, Player eventPlayer) {
		return event.getEvent().getEnchantBlock() != null ? event.getEvent().getEnchantBlock().getLocation()
				: super.findLocationToMatch(object, call, event, eventPlayer);
	}

	// ----- call
	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerItemEnchantEvent event, Player eventPlayer) {
		if (!event.isCancelled()) {
			ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
		}
	}

}
