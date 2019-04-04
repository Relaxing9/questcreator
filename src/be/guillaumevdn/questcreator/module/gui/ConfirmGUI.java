package be.guillaumevdn.questcreator.module.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.gcore.GLocale;
import be.guillaumevdn.gcore.lib.gui.ClickeableItem;
import be.guillaumevdn.gcore.lib.gui.GUI;
import be.guillaumevdn.gcore.lib.gui.ItemData;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.util.Handler;

public abstract class ConfirmGUI extends GUI {

	// base
	public ConfirmGUI(String actionMessageId) {
		super(QuestCreator.inst(), GLocale.GUI_GENERIC_CONFIRMNAME.getLine(), 9, 8);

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
