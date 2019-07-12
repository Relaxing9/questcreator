package com.guillaumevdn.questcreator.module.gui;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;

public abstract class ConfirmGUI extends GUI {

	// base
	public ConfirmGUI(String actionItemName, List<String> actionItemLore) {
		super(QuestCreator.inst(), QuestCreator.inst().getConfiguration().getString("gui.confirm_gui.name", "Confirm action"),
				Utils.getInventorySize(QuestCreator.inst().getConfiguration().getInt("gui.confirm_gui.size", 9)), GUI.SLOTS_0_TO_53);

		// item confirm
		ItemData itemConfirm = QuestCreator.inst().getConfiguration().getItem("gui.confirm_gui.item_confirm");
		if (itemConfirm.getType() == null || itemConfirm.getType().isAir()) itemConfirm.setType(Mat.DIAMOND);
		if (itemConfirm.getAmount() <= 0) itemConfirm.setAmount(1);
		itemConfirm.setName(actionItemName);
		itemConfirm.setLore(actionItemLore);
		setRegularItem(new ClickeableItem(itemConfirm) {
			@Override
			public boolean onClick(final Player player, ClickType clickType, GUI gui, int pageIndex) {
				player.closeInventory();
				onConfirm();
				return true;
			}
		});

		// cancel
		ItemData itemCancel = QuestCreator.inst().getConfiguration().getItem("gui.confirm_gui.item_cancel");
		if (itemCancel.getType() == null || itemCancel.getType().isAir()) itemCancel.setType(Mat.COAL);
		if (itemCancel.getAmount() <= 0) itemCancel.setAmount(1);
		setRegularItem(new ClickeableItem(itemCancel) {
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

	}

	// abstract methods
	protected abstract void onConfirm();
	protected abstract void onCancel();

}
