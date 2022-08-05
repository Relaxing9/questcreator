package com.guillaumevdn.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;

import com.guillaumevdn.questcreator.lib.journal.JournalUtils;

/**
 * @author GuillaumeVDN
 */
public class ItemEvents implements Listener {

	// ----- quest journal
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void event(PlayerPickupItemEvent event) {
		if (JournalUtils.isEnabled() && JournalUtils.isJournal(event.getItem().getItemStack())) {
			event.setCancelled(true);
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void event(PlayerDropItemEvent event) {
		if (JournalUtils.isEnabled() && JournalUtils.isJournal(event.getItemDrop().getItemStack())) {
			event.setCancelled(true);
		}
	}

}
