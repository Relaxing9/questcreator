package com.guillaumevdn.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.gcore.lib.event.NpcAttackEvent;
import com.guillaumevdn.gcore.lib.event.NpcInteractEvent;
import com.guillaumevdn.questcreator.QuestCreator;

public class NpcEvents implements Listener {

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(NpcAttackEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(NpcInteractEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

}
