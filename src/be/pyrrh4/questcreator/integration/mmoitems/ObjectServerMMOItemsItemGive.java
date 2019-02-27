package be.pyrrh4.questcreator.integration.mmoitems;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;

public class ObjectServerMMOItemsItemGive extends AbstractTimerQuestObject {

	// base
	public ObjectServerMMOItemsItemGive(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMMOItems().OBJECT_SERVER_MMOITEMS_ITEM_GIVE);
		registerSetting(new SettingEnum<Type>("item_type", null, true, Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE.getLines()));
		registerSetting(new SettingString("item_id", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Type itemType = getSettingEnum("item_type", Type.class).getParsed(leader);
		String itemId = getSettingString("item_id").getParsed(leader);
		Integer amount = getSettingInteger("amount").getParsed(leader);
		try {
			ItemStack item = MMOItems.getItem(itemType, itemId);
			if (item.getAmount() != amount) {
				item.setAmount(amount);
			}
			give(quest.getLeader().getPlayer(), item);
		} catch (Throwable ignored) {
			QuestCreator.inst().error("Could not give MMOItems item " + itemId + " (type : " + itemType + ")");
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	private static void give(Player player, ItemStack item) {
		if (item == null) return;
		// add to inventory
		int count = item.getAmount();
		for (int slot = 0; slot < player.getInventory().getSize() && count > 0; slot++) {
			ItemStack slotItem = player.getInventory().getItem(slot);
			if (slotItem == null || Mat.from(slotItem).isAir()) {
				int newSlotCount = count;
				if (newSlotCount > item.getMaxStackSize()) {
					count = newSlotCount - item.getMaxStackSize();
					slotItem = item.clone();
					slotItem.setAmount(slotItem.getMaxStackSize());
					player.getInventory().setItem(slot, slotItem);
					continue;
				} else {
					slotItem = item.clone();
					slotItem.setAmount(newSlotCount);
					player.getInventory().setItem(slot, slotItem);
					player.updateInventory();
					return;
				}
			}
			if (item.isSimilar(slotItem)) {
				int newSlotCount = slotItem.getAmount() + count;
				if (newSlotCount > slotItem.getMaxStackSize()) {
					count = newSlotCount - slotItem.getMaxStackSize();
					slotItem.setAmount(slotItem.getMaxStackSize());
					continue;
				} else {
					slotItem.setAmount(newSlotCount);
					player.updateInventory();
					return;
				}
			}
		}
		// remaining, so drop it
		item.setAmount(count);
		player.getWorld().dropItem(player.getEyeLocation(), item);
	}

}
