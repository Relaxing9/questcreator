package com.guillaumevdn.questcreator.integration.autosell;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import com.guillaumevdn.questcreator.QuestCreator;

import me.clip.autosell.events.DropsToInventoryEvent;

public class BlockBreakEventsAutoSell implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(DropsToInventoryEvent event) {
		BlockBreakEvent ev = new BlockBreakEvent(event.getBlock(), event.getPlayer());
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(ev, event.getPlayer(), null);
	}

}
