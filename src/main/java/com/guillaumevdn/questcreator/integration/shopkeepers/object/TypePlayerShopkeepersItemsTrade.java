package com.guillaumevdn.questcreator.integration.shopkeepers.object;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.shopkeepers.element.ElementShopkeepersShopkeeper;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.player.item.AbstractTypePlayerItems;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.nisovin.shopkeepers.api.events.ShopkeeperTradeEvent;
import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;
import com.nisovin.shopkeepers.api.util.UnmodifiableItemStack;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerShopkeepersItemsTrade extends AbstractTypePlayerItems<ShopkeeperTradeEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(ShopkeeperTradeEvent.class, "getPlayer");

	public TypePlayerShopkeepersItemsTrade(String id) {
		super(id, CommonMats.EMERALD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES, EVENT, false);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementShopkeepersShopkeeper(object, "shopkeeper", Need.optional(), TextEditorQC.descriptionIntegrationShopkeepersShopkeeper));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, ShopkeeperTradeEvent event,
			Player eventPlayer) {
		// invalid npc
		Shopkeeper shopkeeper = object.directParseOrNull("shopkeeper", call);
		if (shopkeeper != null && event.getShopkeeper().getId() != shopkeeper.getId()) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected shopkeeper " + shopkeeper.getId() + " but found " + event.getShopkeeper().getId());
			return false;
		}
		// return super for items matching
		return super.match(object, call, progression, event, eventPlayer);
	}

	@Override
	protected List<ItemStack> findItemsToMatch(ShopkeeperTradeEvent event) {
		UnmodifiableItemStack it = event.getTradingRecipe().getResultItem();
		ItemStack stack = it == null ? null : it.copy();
		return stack == null ? new ArrayList<>() : CollectionUtils.asList(stack);
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, ShopkeeperTradeEvent event, Player eventPlayer) {
		return event.getShopkeeper().getLocation();
	}

	@Override
	protected void takeItemLater(ItemStack item, int amount, ShopkeeperTradeEvent event, Player eventPlayer) {
		ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
	}

}
