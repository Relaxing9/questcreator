package com.guillaumevdn.questcreator.task.data;

import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.BoardUsersQC;

/**
 * @author GuillaumeVDN
 */
public class OfflinePlayerDataRemovalTask implements ThrowableRunnable {

	@Override
	public void run() {
		if (ConfigQC.offlinePlayerDataRemovalMillis > 0L) {
			for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
				if (!player.isOnline() && System.currentTimeMillis() - player.getLastPlayed() >= ConfigQC.offlinePlayerDataRemovalMillis) {
					BoardUsersQC.inst().fetchValue(player.getUniqueId(), user -> {
						BoardUsersQC.inst().pullQuests(BukkitThread.ASYNC, user, () -> {
							BoardQuests.inst().deleteElements(BukkitThread.ASYNC,
									user.cachedActiveQuestsStreamResult(str -> str.filter(quest -> quest.getLeader().equals(player.getUniqueId()))
											.map(quest -> quest.getUniqueId()).collect(Collectors.toSet())),
									null);
							BoardUsersQC.inst().deleteElements(BukkitThread.ASYNC, CollectionUtils.asSet(player.getUniqueId()), null);
						});
					}, null, false, false);
				}
			}
		}
	}

}
