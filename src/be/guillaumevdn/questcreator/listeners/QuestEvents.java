package be.guillaumevdn.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.api.QuestDivergeEvent;

public class QuestEvents implements Listener {

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(QuestDivergeEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

}
