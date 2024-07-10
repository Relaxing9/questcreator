package com.guillaumevdn.questcreator.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.statistic.Statistic;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.BoardUsersQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;

/**
 * @author GuillaumeVDN
 */
public class ConnectionEvents implements Listener {

	@EventHandler(priority = EventPriority.LOWEST)
	public void event(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		LogUtils.log(LogType.USER_CONNECTED, player);

		// init board
		BoardUsersQC.inst().pullElementOrCreate(event);

		// load statistics (it's a remote board, and some things such as PlaceholderAPI will only use the local cache to avoid
		// doing async)
		for (Statistic stat : Statistic.values()) {
			BoardStatistics.inst().fetchValue(stat, player.getUniqueId(), null, null, true, true);
		}

		// set log spam if dev
		if (player.getName().equals("GuillaumeVDN")) {
			WorkerQC.inst().toggleLogSpam(player);
		}

		// bungee handling
		BungeeHandler.ifPresentDo(bungee -> {
			bungee.mightDisposeQuestsIfLeaderReconnect.remove(player.getUniqueId());
			bungee.leaderReconnectedHere.add(player.getUniqueId());
			// send reconnect signal
			QuestCreator.inst().operateAsyncLater(() -> {
				bungee.sendForward(bungee.CHANNEL_LEADER_RECONNECTED, (writer, log) -> {
					writer.writeLong(player.getUniqueId().getMostSignificantBits());
					writer.writeLong(player.getUniqueId().getLeastSignificantBits());
					log.add(player.getUniqueId().toString());
				});
			}, null, 1); // 1 tick delay because we can't send a plugin message directly after connecting
			// -
			// quests should NOT load if a coop player joins but the leader is connected somewhere else
			// > that is not done here but in BoardQuests, in onPulledElements
		});
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void event(PlayerQuitEvent event) {
		Player player = event.getPlayer();

		// process quests first
		EventRegistry.inst().PLAYER_QUIT.onEventAfterPreprocessor(event, null, () -> {

			// then dispose data (async obviously... #1762)
			QuestCreator.inst().operateAsync(() -> {
				BoardUsersQC.inst().disposeCacheElement(BukkitThread.ASYNC, player.getUniqueId(), null); // this also sets bungeecord quests to be disposed
																											// later if leader reconnects somewhere else
				LogUtils.log(LogType.USER_DISCONNECTED, player);

				BungeeHandler.ifPresentDo(bungee -> {
					bungee.leaderReconnectedHere.remove(player.getUniqueId());
				});
			});
		});
	}

}
