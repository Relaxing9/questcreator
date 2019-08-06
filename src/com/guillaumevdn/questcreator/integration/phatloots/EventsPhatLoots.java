package com.guillaumevdn.questcreator.integration.phatloots;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.codisimus.plugins.phatloots.events.PlayerLootEvent;
import com.guillaumevdn.questcreator.QuestCreator;

public class EventsPhatLoots implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PlayerLootEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getLooter(), null);
	}

}
