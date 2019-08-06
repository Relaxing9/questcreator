package com.guillaumevdn.questcreator.module.gui;

import java.util.List;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;

public abstract class ActiveQuestSelectorGUI extends GUI {

	// base
	public ActiveQuestSelectorGUI(OfflinePlayer target, String name, List<Quest> quests) {
		super(QuestCreator.inst(), name, 54, GUI.SLOTS_0_TO_53, true);
		// add items
		for (final Quest quest : quests) {
			setRegularItem(new ClickeableItem(new ItemData("quest_" + quest.getUniqueId(), -1, Mat.PAPER, 1, "§a" + (target instanceof Player ? quest.getModel().getName((Player) target) : quest.getModelId()), null)) {
				@Override
				public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					player.closeInventory();
					onSelect(quest);
				}
			});
		}
	}

	// on select
	public abstract void onSelect(Quest quest);

}
