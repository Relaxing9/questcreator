package be.pyrrh4.questcreator.integration.phatloots;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import be.pyrrh4.questcreator.QuestCreator;
import de.articdive.phatloots.events.PlayerLootEvent;

public class EventsPhatLootsDE implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PlayerLootEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

}
