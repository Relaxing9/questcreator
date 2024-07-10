package com.guillaumevdn.questcreator.integration.legacy_npc;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.usernpcs.UserNPC;
import com.guillaumevdn.gcore.data.usernpcs.UserNPCs;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.legacy_npc.ElementNPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.legacy_npc.navigation.navigator.Navigator;
import com.guillaumevdn.gcore.lib.legacy_npc.navigation.navigator.NavigatorResult;
import com.guillaumevdn.gcore.lib.legacy_npc.navigation.pathfinding.Point;
import com.guillaumevdn.gcore.lib.legacy_npc.navigation.pathfinding.movement.MovementFinder;
import com.guillaumevdn.gcore.lib.location.PointTolerance;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

/**
 * @author GuillaumeVDN
 */
public class NavigatingLegacyNPC {

	private int npcId;
	private ElementNPC config;
	private Location target;
	private Double waitForPlayerRadius;
	private ElementNotify waitForPlayersNotify;
	private Long waitForPlayersNotifyDelay;
	private long lastWaitNotify = 0L;
	private Navigator currentNavigator = null;
	private List<Player> players;
	private List<NPC> npcs;

	public NavigatingLegacyNPC(int npcId, ElementNPC config, Location target, Double waitForPlayerRadius, ElementNotify waitForPlayersNotify,
			Long waitForPlayersNotifyDelay) {
		this.npcId = npcId;
		this.config = config;
		this.target = target;
		this.waitForPlayerRadius = waitForPlayerRadius;
		this.waitForPlayersNotify = waitForPlayersNotify;
		this.waitForPlayersNotifyDelay = waitForPlayersNotifyDelay;
	}

	// ----- get
	private boolean hasRunningNavigator() {
		return currentNavigator != null && currentNavigator.isActive();
	}

	private NPC getNPC(Player player) {
		NPC npc = NPCManager.inst().getNpc(player, npcId);
		if (npc == null) {
			NPCManager.inst().spawnNpc(player, npcId);
			npc = NPCManager.inst().getNpc(player, npcId);
		}
		return npc;
	}

	private boolean playersAreGood(List<Player> players) {
		return waitForPlayerRadius == null || waitForPlayerRadius <= 0d || players.stream().allMatch(player -> {
			NPC npc = getNPC(player);
			if (npc == null) {
				return true; // no NPC even though we tried to force spawn it ; consider as good, to finish navigation and teleport NPC at the end
			}
			return player.getWorld().equals(npc.getLocation().getWorld()) && player.getLocation().distance(npc.getLocation()) <= waitForPlayerRadius;
		});
	}

	public Navigator getCurrentGoal() {
		return currentNavigator;
	}

	public Location getTarget() {
		return target;
	}

	// ----- methods
	private NavigatorResult navResult = null;

	private void startNavigator(List<Player> players, Replacer replacer) {
		this.players = players;
		this.npcs = players.stream().map(pl -> getNPC(pl)).filter(npc -> npc != null).collect(Collectors.toList());
		if (!hasRunningNavigator()) {
			NPC replacerNPC = getNPC(replacer.getReplacerData().getPlayer());
			Location start = (replacerNPC != null ? replacerNPC.getLocation() : replacer.getReplacerData().getLocationOrPlayer());
			currentNavigator = new Navigator(start.getWorld(), new Point(target.getBlockX(), target.getBlockY() - 1, target.getBlockZ()), PointTolerance.COORDS,
					MovementFinder.ofProperties(1, -3, false, false), result -> {
						navResult = result;
					}) {

				@Override
				public List<NPC> getNpcs() {
					return npcs;
				}

			};
			currentNavigator.start();
			lastWaitNotify = 0L; // reset notify delay so we can send it again instantly on fail
		}
	}

	public void stopNavigator() {
		if (currentNavigator != null) {
			currentNavigator.end(NavigatorResult.CANCEL);
			currentNavigator = null;
		}
	}

	public void attemptStart(List<Player> players, Replacer replacer) {
		update(players, replacer);
	}

	public boolean update(List<Player> players, Replacer replacer) {
		// is walking
		if (currentNavigator != null) {
			if (navResult == null || navResult.name().contains("FAILURE")) {
				players.forEach(player -> {
					NPC npc = getNPC(player);
					if (npc != null) {
						npc.teleport(target);
					}
				});
				updateNpcDataLocation(target);
				return true;
			} else if (!currentNavigator.isActive()) {
				updateNpcDataLocation(target);
				return navResult.equals(NavigatorResult.SUCCESS); // if it was cancelled (because of players aren't nearby for instance), don't finish ; we'll
																	// need to restart at some point
			}
			// just walking ; maybe stop if players aren't nearby anymore
			if (!playersAreGood(players)) {
				stopNavigator();
				// maybe notify
				if (waitForPlayersNotify != null) {
					waitForPlayersNotify.sendAll(players, replacer);
					lastWaitNotify = System.currentTimeMillis();
				}
			}
			// otherwise update location
			else {
				updateNpcDataLocation(target);
			}
		}
		// not walking ; maybe start if players are good
		else if (playersAreGood(players)) {
			startNavigator(players, replacer);
		}
		// can't start because players aren't good ; maybe notify again if there's a delay
		else if (waitForPlayersNotify != null && waitForPlayersNotifyDelay != null
				&& System.currentTimeMillis() - lastWaitNotify >= waitForPlayersNotifyDelay) {
			waitForPlayersNotify.sendAll(players, replacer);
			lastWaitNotify = System.currentTimeMillis();
		}
		// not over, so return false
		return false;
	}

	private void updateNpcDataLocation(Location location) {
		for (Player player : players) {
			UserNPCs user = UserNPCs.get(player);
			if (user != null) {
				UserNPC userNpc = user.getNPC(this.npcId);
				userNpc.saveNonDefault(this.config, Replacer.justPlayer(player), null, null, null, null, location, null, null, null, null, null, null, null,
						null);
				user.updateNpc(this.npcId, userNpc);
			}
		}
	}

}