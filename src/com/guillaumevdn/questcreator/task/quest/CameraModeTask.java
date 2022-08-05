package com.guillaumevdn.questcreator.task.quest;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;

/**
 * @author GuillaumeVDN
 */
public class CameraModeTask implements ThrowableRunnable {

	private static final RWHashMap<UUID, Location> cameraModeLocations = new RWHashMap<>(10, 1f);

	public static void clearPlayer(UUID player) {  // #2592, when starting the camera mode once again later in the same quest, the player be teleported back
		cameraModeLocations.clear();
	}

	@Override
	public void run() {
		Set<Player> processedPlayers = new HashSet<>();
		BoardQuests.inst().iterateCache((__, quest) -> {
			if (quest.isCameraMode()) {
				quest.getOnlinePlayers().forEach(player -> {
					if (!processedPlayers.add(player)) {
						return;
					}
					if (!player.isFlying()) {
						player.setAllowFlight(true);
						player.setFlying(true);
					}
					Location lastKnown = cameraModeLocations.get(player.getUniqueId());
					Location playerLocation = player.getLocation();
					double distance = lastKnown != null && lastKnown.getWorld().equals(player.getWorld()) ? lastKnown.distance(playerLocation) : 6d;
					if (distance > 5d) {  // not registered yet, or teleported, or changed world
						cameraModeLocations.put(player.getUniqueId(), playerLocation.clone());
					} else if (ConfigQC.cameraModeLockView) {  // teleport them if camera mode locks view
						player.teleport(lastKnown, TeleportCause.PLUGIN);
					} else if (distance > 0.05d) {  // teleport them if moved
						lastKnown.setYaw(playerLocation.getYaw());
						lastKnown.setPitch(playerLocation.getPitch());
						player.teleport(lastKnown, TeleportCause.PLUGIN);
					}
				});
			}
		});
	}

}
