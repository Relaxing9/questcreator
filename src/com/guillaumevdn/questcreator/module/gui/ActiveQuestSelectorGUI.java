package com.guillaumevdn.questcreator.module.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.gui.ClickTolerance;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.Quest;

public abstract class ActiveQuestSelectorGUI extends GUI {

	// base
	public ActiveQuestSelectorGUI(Player target, String name) {
		super(QuestCreator.inst(), name, 54, GUI.SLOTS_0_TO_53, true, ClickTolerance.ONLY_TOP);

		// add items
		for (final Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(target))) {
			setRegularItem(new ClickeableItem(new ItemData("quest_" + quest.getUniqueId(), -1, Mat.PAPER, 1, "§a" + quest.getModel().getName(target), null)) {
				@Override
				public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					player.closeInventory();
					onSelect(quest);
					return true;
				}
			});
		}
	}

	// on select
	public abstract void onSelect(Quest quest);

}
