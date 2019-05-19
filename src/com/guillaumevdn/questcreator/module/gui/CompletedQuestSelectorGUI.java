package com.guillaumevdn.questcreator.module.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.lib.gui.ClickTolerance;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.model.Model;

public abstract class CompletedQuestSelectorGUI extends GUI {

	// base
	public CompletedQuestSelectorGUI(Player target, String name) {
		super(QuestCreator.inst(), name, 54, GUI.SLOTS_0_TO_53, true, ClickTolerance.ONLY_TOP);

		// add items
		QCUser questCreatorUser =QCUser.get(target);
		for (final String modelId : questCreatorUser.getQuestHistoryModelsIds()) {
			ItemData item;
			Model model = QuestCreator.inst().getModuleManager().getModel(modelId);
			if (model == null) {
				item = new ItemData("quest_" + modelId, -1, Mat.PAPER, 1, "§7Quest : " + modelId, Utils.asList("§7(unknown quest model)"));
			} else {
				item = new ItemData("quest_" + model.getId(), -1, Mat.PAPER, 1, "§a" + model.getName(target), null);
			}
			setRegularItem(new ClickeableItem(item) {
				@Override
				public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					player.closeInventory();
					onSelect(modelId);
					return true;
				}
			});
		}
	}

	// on select
	public abstract void onSelect(String modelId);

}
