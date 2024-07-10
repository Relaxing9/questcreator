package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.List;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.element.container.ElementItemObjective;
import com.guillaumevdn.questcreator.lib.event.PlayerSmeltItemsEvent;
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
public class TypePlayerItemsMelt extends AbstractTypePlayerItems<PlayerSmeltItemsEvent> {

	public TypePlayerItemsMelt(String id) {
		super(id, CommonMats.POTION, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_MELT_ITEMS, false);
	}

	// ----- call
	@Override
	protected List<ItemStack> findItemsToMatch(PlayerSmeltItemsEvent event) {
		return CollectionUtils.asList(event.getSmelt().values());
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerSmeltItemsEvent event, Player eventPlayer) {
		return event.getFurnace().getLocation() != null ? event.getFurnace().getLocation() : super.findLocationToMatch(object, call, event, eventPlayer);
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerSmeltItemsEvent event, Player eventPlayer) {
		Map<ElementItemObjective, List<ItemStack>> matching = matchingItems.get(event);
		if (matching != null) {
			matching.forEach((matchingItem, eventItems) -> {

				// alter progression
				int amount = eventItems.stream().mapToInt(it -> it.getAmount()).sum();
				int remaining = (int) (progression.getPart(matchingItem.getId()).getB() - progression.getPart(matchingItem.getId()).getA());
				progression.alterPart(matchingItem.getId(), (double) amount);

				// take items (right now, from furnace inventory)
				if (matchingItem.getTake().parse(call).orElse(false)) {
					int toTake = remaining < amount ? remaining : amount;
					for (int slot : event.getSmelt().keySet()) {
						ItemStack smelt = event.getSmelt().get(slot);
						ItemStack eventItem = eventItems.stream().filter(it -> it == smelt).findFirst().orElse(null);
						if (eventItem != null) {
							if (toTake < eventItem.getAmount()) {
								toTake = 0;
								eventItem.setAmount(eventItem.getAmount() - toTake);
								event.getInventoryAfter().getInventory().setItem(slot, eventItem);
								return;
							} else {
								toTake -= eventItem.getAmount();
								event.getInventoryAfter().getInventory().clear(slot);
							}
						}
					}
				}
			});
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching items for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

}
