package com.guillaumevdn.questcreator.integration.dungeonsxl;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;

import de.erethon.dungeonsxl.event.dgroup.DGroupFinishDungeonEvent;
import de.erethon.dungeonsxl.event.dgroup.DGroupFinishFloorEvent;
import de.erethon.dungeonsxl.event.dgroup.DGroupStartFloorEvent;
import de.erethon.dungeonsxl.event.dmob.DMobDeathEvent;

public class EventsDungeonsXL implements Listener {
	
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(DGroupStartFloorEvent event) {
		for (OfflinePlayer pl : event.getDGroup().getPlayers().getOfflinePlayers()) {
			Player player = pl.getPlayer();
			if (player != null) {
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(DMobDeathEvent event) {
		Entity killer = event.getDMob().getEntity().getKiller();
		if (Utils.instanceOf(killer, Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) killer, null);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(DGroupFinishDungeonEvent event) {
		for (OfflinePlayer pl : event.getDGroup().getPlayers().getOfflinePlayers()) {
			Player player = pl.getPlayer();
			if (player != null) {
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(DGroupFinishFloorEvent event) {
		for (OfflinePlayer pl : event.getDGroup().getPlayers().getOfflinePlayers()) {
			Player player = pl.getPlayer();
			if (player != null) {
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
			}
		}
	}

}
