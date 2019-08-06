package com.guillaumevdn.questcreator.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;

public class VehicleEvents implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(VehicleEnterEvent event) {
		if (Utils.instanceOf(event.getEntered(), Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) event.getEntered(), null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(VehicleExitEvent event) {
		if (Utils.instanceOf(event.getExited(), Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) event.getExited(), null);
		}
	}

}
