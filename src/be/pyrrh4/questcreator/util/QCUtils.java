package be.pyrrh4.questcreator.util;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import be.pyrrh4.pyrcore.lib.parseable.container.CPItem;
import be.pyrrh4.pyrcore.lib.parseable.list.LPItem;
import be.pyrrh4.questcreator.data.Quest;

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

}
