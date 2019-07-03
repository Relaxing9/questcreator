package com.guillaumevdn.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;

import com.guillaumevdn.questcreator.QuestCreator;

public class Events_1_9_4 implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(EntityToggleGlideEvent event) {
		QuestCreator.inst().getQuestManager().checkPlayerEvent(event, event.getEntity());
	}

}
