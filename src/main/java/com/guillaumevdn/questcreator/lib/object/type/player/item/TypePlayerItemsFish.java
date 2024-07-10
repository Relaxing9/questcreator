package com.guillaumevdn.questcreator.lib.object.type.player.item;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.event.PlayerItemFishEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerItemsFish extends AbstractTypePlayerItems<PlayerItemFishEvent> {

	public TypePlayerItemsFish(String id) {
		super(id, CommonMats.FISHING_ROD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_FISH, false, "getCaught", "getItemStack");
	}

	// ----- call
	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerItemFishEvent event, Player eventPlayer) {
		return event.getCaught().getLocation();
	}

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerItemFishEvent event,
			Player eventPlayer) {
		WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> caught item : " + ItemUtils.describe(event.getCaught().getItemStack()));
		return super.match(object, call, progression, event, eventPlayer);
	}

	// ----- take
	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerItemFishEvent event, Player eventPlayer) {
		if (!event.isCancelled()) {
			if (item.getAmount() > amount) {
				item.setAmount(item.getAmount() - amount);
				event.getCaught().setItemStack(item);
			} else {
				event.getCaught().remove();
			}
		}
	}

}
