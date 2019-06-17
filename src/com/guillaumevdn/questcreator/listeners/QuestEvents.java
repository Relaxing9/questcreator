package com.guillaumevdn.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.api.QuestDivergeEvent;

public class QuestEvents implements Listener {

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(QuestDivergeEvent event) {
		QuestCreator.inst().getQuestManager().checkPlayerEvent(event, event.getPlayer());
	}

}
