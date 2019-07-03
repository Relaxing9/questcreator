package com.guillaumevdn.questcreator.integration.mythicmobs;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;

import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicMobDeathEvent;

public class EventsMythicMobs implements Listener {
	
	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(MythicMobDeathEvent event) {
		QuestCreator.inst().getQuestManager().checkPlayerEvent(event, event.getKiller());
	}
	
}
