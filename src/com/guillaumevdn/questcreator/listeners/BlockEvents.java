package com.guillaumevdn.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.world.StructureGrowEvent;

import com.guillaumevdn.questcreator.QuestCreator;

public class BlockEvents implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(StructureGrowEvent event) {
		if (event.getPlayer() != null) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(BlockPlaceEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

}
