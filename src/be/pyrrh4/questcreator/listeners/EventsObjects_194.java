package be.pyrrh4.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;

import be.pyrrh4.questcreator.QuestCreator;

public class EventsObjects_194 implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(EntityToggleGlideEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

}
