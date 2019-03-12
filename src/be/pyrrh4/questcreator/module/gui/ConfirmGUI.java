package be.pyrrh4.questcreator.module.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.gui.ClickeableItem;
import be.pyrrh4.pyrcore.lib.gui.GUI;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Handler;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;

public abstract class ConfirmGUI extends GUI {

	// base
	public ConfirmGUI(String actionMessageId) {
		super(QuestCreator.inst(), PCLocale.GUI_GENERIC_CONFIRMNAME.getLine(), 9, 8);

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
