package be.pyrrh4.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAchievementAwardedEvent;

import be.pyrrh4.questcreator.QuestCreator;


public class EventsObjects_pre112 implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PlayerAchievementAwardedEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

}
