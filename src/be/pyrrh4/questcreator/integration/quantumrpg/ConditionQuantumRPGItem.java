package be.pyrrh4.questcreator.integration.quantumrpg;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;
import su.nightexpress.quantumrpg.api.ItemAPI;
import su.nightexpress.quantumrpg.modules.EModule;

public class ConditionQuantumRPGItem extends Condition {

	// base
	public ConditionQuantumRPGItem(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationQuantumRPG().CONDITION_QUANTUMRPG_ITEM);
		registerSetting(new SettingEnum<Operation>("operation", "HAS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingEnum<EModule>("module", null, true, EModule.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGMODULELORE.getLines()));
		registerSetting(new SettingString("item_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
		EModule module = getSettingEnum("module", EModule.class).getParsed(parsingPlayer);
		String itemName = getSettingString("item_name").getParsed(parsingPlayer);
		Integer amount = getSettingInteger("amount").getParsed(parsingPlayer);
		int count = 0;
		for (ItemStack item : player.getInventory().getContents()) {
			if (item != null && module.equals(ItemAPI.getItemModule(item)) && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().equals(itemName)) {
				count += item.getAmount();
			}
		}
		return count > 0 ? (operation.equals(Operation.HAS) && count >= amount) : operation.equals(Operation.HAS_NOT);
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		if (getTakeAfterCompletion(parsingPlayer)) {
			Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
			if (operation.equals(Operation.HAS)) {
				EModule module = getSettingEnum("module", EModule.class).getParsed(parsingPlayer);
				String itemName = getSettingString("item_name").getParsed(parsingPlayer);
				Integer amount = getSettingInteger("amount").getParsed(parsingPlayer);
				int count = amount;
				for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
					ItemStack item = player.getInventory().getItem(slot);
					if (item != null && module.equals(ItemAPI.getItemModule(item)) && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().equals(itemName)) {
						int newCount = item.getAmount() - count;
						if (newCount <= 0) {
							count = -newCount;
							player.getInventory().setItem(slot, null);
						} else {
							count = 0;
							item.setAmount(newCount);
							player.getInventory().setItem(slot, item);
						}
					}
					if (count == 0) break;
				}
			}
		}
	}

	// operation
	public static enum Operation {
		HAS, HAS_NOT;
	}

}
