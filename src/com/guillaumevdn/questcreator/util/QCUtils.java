package com.guillaumevdn.questcreator.util;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.parseable.container.CPItem;
import com.guillaumevdn.gcore.lib.parseable.list.LPItem;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.module.quest.QuestError;

public class QCUtils {

	// nbt tags
	public static final String NBT_TAG_QUEST = "questcreator_quest";

	// drop items
	public static void giveItems(LPItem items, Player player, Player parser, Quest linkedQuest) {
		for (CPItem item : items.getElements().values()) {
			ItemStack stack = item.getParsedValue(parser).getItemStack();
			if (linkedQuest != null) {
				ItemStack nbtStack = linkedQuest.linkItem(stack);
				if (nbtStack != null) stack = nbtStack;
			}
			if (player.getInventory().firstEmpty() == -1) {
				player.getWorld().dropItem(player.getEyeLocation(), stack);
			} else {
				player.getInventory().addItem(stack);
				player.updateInventory();
			}
		}
	}

	// get active quests
	public static Quest getActiveQuest(List<Quest> quests, String modelId) {
		for (Quest quest : quests) {
			try {
				if (quest.getModel().getId().equals(modelId)) {
					return quest;
				}
			} catch (QuestError e) {
				e.printStackTrace();
			}
		}
		return null;
	}

}
