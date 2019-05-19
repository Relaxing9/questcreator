package com.guillaumevdn.questcreator.module.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Handler;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;

public abstract class ConfirmGUI extends GUI {

	// base
	public ConfirmGUI(String actionMessageId) {
		super(QuestCreator.inst(), GLocale.GUI_GENERIC_CONFIRMNAME.getLine(), 9, GUI.SLOTS_0_TO_8);

		// confirm
		setRegularItem(new ClickeableItem(new ItemData("confirm", 2, Mat.DIAMOND, 1, QCLocale.GUI_QUESTCREATOR_CONFIRMITEMCONFIRM.getLine(), QCLocale.GUI_QUESTCREATOR_CONFIRMITEMCONFIRMLORE.getLines())) {
			@Override
			public boolean onClick(final Player player, ClickType clickType, GUI gui, int pageIndex) {
				onConfirm();
				new Handler() {
					@Override
					public void execute() {
						player.closeInventory();
					}
				}.runSyncLater(1L);
				return true;
			}
		});

		// cancel
		setRegularItem(new ClickeableItem(new ItemData("cancel", 6, Mat.COAL, 1, QCLocale.GUI_QUESTCREATOR_CONFIRMITEMCANCEL.getLine(), null)) {
			@Override
			public boolean onClick(final Player player, ClickType clickType, GUI gui, int pageIndex) {
				new Handler() {
					@Override
					public void execute() {
						player.closeInventory();
					}
				}.runSyncLater(1L);
				return true;
			}
		});
	}

	// abstract methods
	protected abstract void onConfirm();

}
