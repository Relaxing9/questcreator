package be.pyrrh4.questcreator.module.gui;

import java.util.Collection;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.lib.gui.ClickeableItem;
import be.pyrrh4.pyrcore.lib.gui.GUI;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.module.StartCause;
import be.pyrrh4.questcreator.module.model.Model;

public abstract class ModelSelectGUI extends GUI {

	// base
	public ModelSelectGUI(Player player, Collection<Model> models, StartCause startCause) {
		super(QuestCreator.inst(), QCLocale.GUI_QUESTCREATOR_MODELSELECTNAME.getLine(), Utils.getInventorySize(models.size()), 53);
		// add models
		for (final Model model : models) {
			QCUser user = QCUser.get(player);
			ItemData item = QuestCreator.inst().getGuiManager().getQuestItem(model, player, user, startCause, -1, false, true, true, true);
			if (item != null) {
				item.setSlot(-1);
				setRegularItem(new ClickeableItem(item) {
					@Override
					public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
						onSelect(model);
						return true;
					}
				});
			}
		}
	}

	// abstract methods
	protected abstract void onSelect(Model model);

}
