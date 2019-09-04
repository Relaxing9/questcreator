package com.guillaumevdn.questcreator.integration.advancedmobarena;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;

import su.nightexpress.ama.api.events.ArenaEndEvent;
import su.nightexpress.ama.api.events.ArenaStartEvent;
import su.nightexpress.ama.api.events.ArenaWaveCompleteEvent;
import su.nightexpress.ama.api.events.ArenaWaveStartEvent;
import su.nightexpress.ama.arena.objects.ArenaPlayer;
import su.nightexpress.ama.arena.objects.types.EndType;

/**
 * @author GuillaumeVDN
 */
public class EventsAdvancedMobArena implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(ArenaEndEvent event) {
		if (event.getReason().equals(EndType.FINISH)) {
			for (ArenaPlayer arenaPlayer : event.getArena().getPlayers()) {
				Player player = arenaPlayer.getPlayer();
				if (player != null) {
					QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(ArenaStartEvent event) {
		for (ArenaPlayer arenaPlayer : event.getArena().getPlayers()) {
			Player player = arenaPlayer.getPlayer();
			if (player != null) {
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(ArenaWaveStartEvent event) {
		for (ArenaPlayer arenaPlayer : event.getArena().getPlayers()) {
			Player player = arenaPlayer.getPlayer();
			if (player != null) {
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(ArenaWaveCompleteEvent event) {
		for (ArenaPlayer arenaPlayer : event.getArena().getPlayers()) {
			Player player = arenaPlayer.getPlayer();
			if (player != null) {
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, player, null);
			}
		}
	}

}
