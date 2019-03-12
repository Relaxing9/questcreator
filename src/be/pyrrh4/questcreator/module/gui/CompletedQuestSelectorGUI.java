package be.pyrrh4.questcreator.module.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.lib.gui.ClickTolerance;
import be.pyrrh4.pyrcore.lib.gui.ClickeableItem;
import be.pyrrh4.pyrcore.lib.gui.GUI;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.module.model.Model;

public abstract class CompletedQuestSelectorGUI extends GUI {

	// base
	public CompletedQuestSelectorGUI(Player target, String name) {
		super(QuestCreator.inst(), name, 54, 53, true, ClickTolerance.ONLY_TOP);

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
