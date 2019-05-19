package com.guillaumevdn.questcreator.module.gui;

import java.util.Collection;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.model.Model;

public abstract class ModelSelectGUI extends GUI {

	// base
	public ModelSelectGUI(Player player, Collection<Model> models) {
		super(QuestCreator.inst(), QCLocale.GUI_QUESTCREATOR_MODELSELECTNAME.getLine(), Utils.getInventorySize(models.size()), GUI.SLOTS_0_TO_53);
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
