package com.guillaumevdn.questcreator.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;

import com.guillaumevdn.questcreator.QuestCreator;

public class VehicleEvents implements Listener {

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(VehicleEnterEvent event) {
		QuestCreator.inst().getQuestManager().checkPlayerEvent(event, event.getEntered());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(VehicleExitEvent event) {
		QuestCreator.inst().getQuestManager().checkPlayerEvent(event, event.getExited());
	}

}
