package be.pyrrh4.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.api.QuestDivergeEvent;

public class QuestEvents implements Listener {

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(QuestDivergeEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

}
