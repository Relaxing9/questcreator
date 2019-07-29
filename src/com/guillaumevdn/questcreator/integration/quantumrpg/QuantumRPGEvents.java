package com.guillaumevdn.questcreator.integration.quantumrpg;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;

import su.nightexpress.quantumrpg.api.events.QuantumEntityItemPickupEvent;

public class QuantumRPGEvents implements Listener {

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void event(QuantumEntityItemPickupEvent event) {
		QuestCreator.inst().getQuestManager().checkPlayerEvent(event, event.getEntity());
	}

	/*@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void event(QuantumPlayerCustomItemUseEvent event) {
		QuestCreator.inst().getQuestManager().checkPlayerEvent(event, event.getPlayer());
	}

	// FIXME : register all events*/

}
