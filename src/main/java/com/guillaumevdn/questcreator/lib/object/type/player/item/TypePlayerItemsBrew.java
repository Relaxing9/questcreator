package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.element.container.ElementItemObjective;
import com.guillaumevdn.questcreator.lib.event.PlayerBrewPotionEvent;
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
public class TypePlayerItemsBrew extends AbstractTypePlayerItems<PlayerBrewPotionEvent> {

	public TypePlayerItemsBrew(String id) {
		super(id, CommonMats.POTION, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_BREW_POTIONS, false);
	}

	// ----- call
	@Override
	protected List<ItemStack> findItemsToMatch(PlayerBrewPotionEvent event) {
		return CollectionUtils.asList(event.getBrew());
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerBrewPotionEvent event, Player eventPlayer) {
		Map<ElementItemObjective, List<ItemStack>> matching = matchingItems.get(event); // only one element since there's only one item per event
		if (matching != null) {
			matching.forEach((matchingItem, eventItems) -> {
				ItemStack eventItem = eventItems.get(0);
				// alter progression
				int remaining = (int) (progression.getPart(matchingItem.getId()).getB() - progression.getPart(matchingItem.getId()).getA());
				progression.alterPart(matchingItem.getId(), (double) eventItem.getAmount());
				// take items (right now, from brewing stand inventory)
				if (matchingItem.getTake().parse(call).orElse(false)) {
					int toTake = remaining < eventItem.getAmount() ? remaining : eventItem.getAmount();
					if (toTake < eventItem.getAmount()) {
						eventItem.setAmount(eventItem.getAmount() - toTake);
						event.getStand().getInventory().setItem(event.getSlot(), eventItem);
					} else {
						event.getStand().getInventory().clear(event.getSlot());
					}
				}
			});
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching items for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

}
