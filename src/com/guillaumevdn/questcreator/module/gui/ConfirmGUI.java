package com.guillaumevdn.questcreator.module.gui;

import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;

public abstract class ConfirmGUI extends GUI {

	// static base
	private static final Map<String, ItemData> DEFAULT_ITEMS = Utils.asMap(
			"item_confirm_startquest", new ItemData("item_confirm_startquest", 3, Mat.GREEN_WOOL, 1, "§aConfirm", Utils.asList("§7Start quest {quest}")),
			"item_confirm_cancelquest", new ItemData("item_confirm_cancelquest", 3, Mat.GREEN_WOOL, 1, "§aConfirm", Utils.asList("§7Cancel quest {quest}")),
			"item_confirm_quitcoopquest", new ItemData("item_confirm_quitcoopquest", 3, Mat.GREEN_WOOL, 1, "§aConfirm", Utils.asList("§7Quit coop quest {quest}"))
			);

	// base
	public ConfirmGUI(String itemConfigPath, Object... replacements) {
		super(QuestCreator.inst(), QuestCreator.inst().getConfiguration().getStringFormatted("gui.confirm_gui.name", "Confirm action"), Utils.getInventorySize(QuestCreator.inst().getConfiguration().getInt("gui.confirm_gui.size", 9)), GUI.SLOTS_0_TO_53);
		try {
			// item confirm
			ItemData confirmItem = QuestCreator.inst().getConfiguration().getItem("gui.confirm_gui." + itemConfigPath);
			if (confirmItem == null) confirmItem = DEFAULT_ITEMS.get(itemConfigPath);
			setRegularItem(new ClickeableItem(new ItemData(confirmItem.getId(), confirmItem.getSlot(), confirmItem.getItemStack(replacements))) {
				@Override
				public boolean onClick(final Player player, ClickType clickType, GUI gui, int pageIndex) {
					player.closeInventory();
					onConfirm();
					return true;
				}
			});
			// cancel
			setRegularItem(new ClickeableItem(QuestCreator.inst().getConfiguration().getItem("gui.confirm_gui.item_cancel")) {
				@Override
				public boolean onClick(final Player player, ClickType clickType, GUI gui, int pageIndex) {
					player.closeInventory();
					onCancel();
					return true;
				}
			});
			// other items
			for (ItemData item : QuestCreator.inst().getConfiguration().getItems("gui.confirm_gui.items")) {
				setRegularItem(new ClickeableItem(item));
			}
		} catch (Throwable error) {
			error.printStackTrace();
			QuestCreator.inst().error("Couldn't initialize confirmation GUI for item config path " + itemConfigPath);
		}
	}

	// proceed
	public void openOrConfirm(Player player, String booleanConfigPath) {
		// open GUI to confirm
		if (QuestCreator.inst().getConfiguration().getBoolean("gui.confirm_gui." + booleanConfigPath, true)) {
			open(player);
		}
		// directly confirm
		else {
			onConfirm();
		}
	}

	// abstract methods
	protected abstract void onConfirm();
	protected abstract void onCancel();

}
