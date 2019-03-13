package be.pyrrh4.questcreator.module.gui;

import java.util.Collection;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.lib.gui.ClickeableItem;
import be.pyrrh4.pyrcore.lib.gui.GUI;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.model.Model;

public abstract class ModelSelectGUI extends GUI {

	// base
	public ModelSelectGUI(Player player, Collection<Model> models) {
		super(QuestCreator.inst(), QCLocale.GUI_QUESTCREATOR_MODELSELECTNAME.getLine(), Utils.getInventorySize(models.size()), 53);
		// add models
		for (final Model model : models) {
			setRegularItem(new ClickeableItem(new ItemData("quest_" + model.getId(), -1, Mat.WRITABLE_BOOK, 1, "§6" + model.getId(), null)) {
				@Override
				public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					onSelect(model);
					return true;
				}
			});
		}
	}

	// abstract methods
	protected abstract void onSelect(Model model);

}
