package com.guillaumevdn.questcreator.lib.journal;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.user.UserQC;

/**
 * @author GuillaumeVDN
 */
public final class JournalUtils {

	public static boolean isEnabled() {
		return NumberUtils.isInRange(ConfigQC.hotbarJournalSlot, 0, 8);
	}

	public static boolean isJournal(ItemStack item) {
		try {
			return new NBTItem(item).hasKey(JournalBuilder.NBT_TAG_JOURNAL);
		} catch (Throwable ignored) {
		}
		return false;
	}

	public static void attemptGive(Player player) {
		// not enabled
		if (!isEnabled()) {
			remove(player);
			return;
		}
		// if loaded
		UserQC.forCached(player, user -> {
			if (user.isJournalToggle()) {
				ItemStack journal;
				try {
					journal = new JournalBuilder(player, user).buildItem();
				} catch (Throwable exception) {
					QuestCreator.inst().getMainLogger().error("Couldn't create quest journal for " + player.getName(), exception);
					return;
				}
				// copy or drop item on slot if not a quest journal
				ItemStack item = player.getInventory().getItem(ConfigQC.hotbarJournalSlot);
				if (!JournalBuilder.ITEM_TYPE.match(item)) { // only checking type ; it's very unlikely that they will have another book in that precise slot on
																// a journal-enabled server (if that ever happens, then I'm a lazy b*tch)
					int first = player.getInventory().firstEmpty();
					if (first == -1) {
						player.getWorld().dropItem(player.getEyeLocation(), item);
					} else {
						player.getInventory().setItem(player.getInventory().firstEmpty(), item);
					}
				}
				// set new journal
				player.getInventory().setItem(ConfigQC.hotbarJournalSlot, journal);
				player.updateInventory();
			}
		});
	}

	public static void remove(Player player) {
		for (int slot = 0; slot < 36; ++slot) {
			if (isJournal(player.getInventory().getItem(slot))) {
				player.getInventory().clear(slot);
			}
		}
		player.updateInventory();
	}

}
