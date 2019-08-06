package com.guillaumevdn.questcreator.integration.mcmmo;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.gmail.nossr50.events.experience.McMMOPlayerLevelUpEvent;
import com.gmail.nossr50.events.experience.McMMOPlayerXpGainEvent;
import com.guillaumevdn.questcreator.QuestCreator;

public class EventsMcMMO implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(McMMOPlayerXpGainEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(McMMOPlayerLevelUpEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

}
