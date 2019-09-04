package com.guillaumevdn.questcreator.module.gui;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.util.QuestAwaitingQueue;

public class QueueManagementGUI extends GUI {

	// base
	public QueueManagementGUI(UserInfo user, String name, Player clicker) {
		super(QuestCreator.inst(), name, 54, GUI.SLOTS_0_TO_53, true);
		// get queues
		List<QuestAwaitingQueue> awaiting = QuestCreator.inst().getData().getQuestQueue().getAll(user);
		// add items
		for (final QuestAwaitingQueue queue : awaiting) {
			Model model = QuestCreator.inst().getModuleManager().getModel(queue.getModel());
			if (model == null) continue;
			List<QuestAwaitingQueue> modelQueue = QuestCreator.inst().getData().getQuestQueue().get(model.getId());
			setRegularItem(new ClickeableItem(new ItemData("queue_" + queue.getUniqueId(), -1, Mat.PAPER, 1, "§a" + model.getName(clicker), QCLocale.GUI_QUESTCREATOR_QUEUEITEMLORE.getLines("{place}", (modelQueue.indexOf(queue) + 1), "{size}", modelQueue.size(), "{players}", Utils.asNiceString(UserInfo.getPlayerNames(queue.getAllPlayers()), true)))) {
				@Override
				public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					if (clickType.equals(ClickType.RIGHT)) {
						player.closeInventory();
						QuestCreator.inst().getData().getQuestQueue().removeQueue(queue);
					}
				}
			});
		}
	}

}
