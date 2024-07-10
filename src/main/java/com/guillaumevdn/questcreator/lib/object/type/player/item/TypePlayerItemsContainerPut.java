package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.event.PlayerManipulatedContainerEvent;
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
public class TypePlayerItemsContainerPut extends AbstractTypePlayerItems<PlayerManipulatedContainerEvent> {

	public TypePlayerItemsContainerPut(String id) {
		super(id, CommonMats.CHEST, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_MANIPULATED_CONTAINER, true);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addInventoryTypeList("inventory_types", Need.optional(), TextEditorQC.descriptionObjectTypePlayerItemsContainerPutInventoryTypes);
		object.addIntegerList("inventory_slots", Need.optional(), TextEditorQC.descriptionObjectTypePlayerItemsContainerPutInventorySlots);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerManipulatedContainerEvent event, Player eventPlayer) {
		List<InventoryType> inventoryTypes = object.parseElementAsList("inventory_types", InventoryType.class, call).orEmptyList();
		if (inventoryTypes != null && !inventoryTypes.isEmpty() && !inventoryTypes.contains(event.getContainerAfter().getInventory().getType())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of inventory type " + inventoryTypes + " but found " + event.getContainerAfter().getInventory().getType());
			return false;
		}
		List<Integer> inventorySlots = object.parseElementAsList("inventory_slots", Integer.class, call).orEmptyList();
		if (inventorySlots != null && !inventorySlots.isEmpty() && !inventorySlots.contains(event.getEvent().getRawSlot())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of inventory slots " + inventorySlots + " but found " + event);
			return false;
		}
		return super.match(object, call, progression, event, eventPlayer);
	}

	@Override
	protected List<ItemStack> findItemsToMatch(PlayerManipulatedContainerEvent event) {
		return CollectionUtils.asList(event.getAdded().values());
	}

	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerManipulatedContainerEvent event, Player eventPlayer) {
		ItemUtils.take(event.getContainerAfter().getInventory(), item, amount, ItemCheck.ExactSame);
	}

}
