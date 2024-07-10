package com.guillaumevdn.questcreator.integration.citizens;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;

import net.citizensnpcs.api.ai.goals.MoveToGoal;
import net.citizensnpcs.api.ai.tree.BehaviorStatus;
import net.citizensnpcs.api.event.SpawnReason;
import net.citizensnpcs.api.npc.NPC;

/**
 * @author GuillaumeVDN
 */
public class NavigatingCitizensNPC {

	private NPC npc;
	private Position target;
	private Double waitForPlayerRadius;
	private ElementNotify waitForPlayersNotify;
	private Long waitForPlayersNotifyDelay;
	private long lastWaitNotify = 0L;
	private MoveToGoal currentGoal = null;

	public NavigatingCitizensNPC(NPC npc, Position target, Double waitForPlayerRadius, ElementNotify waitForPlayersNotify, Long waitForPlayersNotifyDelay) {
		this.npc = npc;
		this.target = target;
		this.waitForPlayerRadius = waitForPlayerRadius;
		this.waitForPlayersNotify = waitForPlayersNotify;
		this.waitForPlayersNotifyDelay = waitForPlayersNotifyDelay;
	}

	// ----- get
	private boolean hasRunningGoal() {
		return currentGoal != null && currentGoal.run().equals(BehaviorStatus.RUNNING);
	}

	private boolean playersAreGood(List<Player> players) {
		return waitForPlayerRadius == null || waitForPlayerRadius <= 0d
				|| players.stream().allMatch(player -> player.getWorld().equals(npc.getEntity().getWorld())
						&& player.getLocation().distance(npc.getEntity().getLocation()) <= waitForPlayerRadius);
	}

	public MoveToGoal getCurrentGoal() {
		return currentGoal;
	}

	public Position getTarget() {
		return target;
	}

	// ----- methods
	private void startGoal() {
		if (!hasRunningGoal()) {
			currentGoal = new MoveToGoal(npc, target.findRandom());
			npc.getDefaultGoalController().addGoal(currentGoal, 1 /* priority */);
			lastWaitNotify = 0L; // reset notify delay so we can send it again instantly on fail
		}
	}

	public void stopGoal() {
		if (currentGoal != null) {
			currentGoal.reset();
			npc.getDefaultGoalController().removeGoal(currentGoal);
			currentGoal = null;
		}
	}

	public boolean attemptStart(List<Player> players, Replacer replacer) {
		Location spawnLocation = com.guillaumevdn.gcore.integration.citizens.IntegrationInstanceCitizens.getNPCLocation(npc);
		if (spawnLocation == null) {
			spawnLocation = !players.isEmpty() ? players.stream().findAny().orElse(null).getLocation() : null;
		}
		if (spawnLocation == null) {
			npc.teleport(target.findRandom(), TeleportCause.PLUGIN);
			return false;
		}
		npc.spawn(spawnLocation, SpawnReason.PLUGIN);
		update(players, replacer);
		return true;
	}

	public boolean update(List<Player> players, Replacer replacer) {
		// is walking
		if (currentGoal != null) {
			BehaviorStatus status = currentGoal.run();
			if (status.equals(BehaviorStatus.SUCCESS)) {
				stopGoal(); // still force goal to actually stop, otherwise NPC is stuck there
				return true;
			} else if (!status.equals(BehaviorStatus.RUNNING)) {
				stopGoal(); // still force goal to actually stop, otherwise NPC is stuck there
				npc.teleport(target.findRandom(), TeleportCause.PLUGIN);
				return true;
			} else if (target.match(npc.getEntity().getLocation())) { // citizens pathfinding seems to be very precise (too much) so we're just gonna check
																		// manually if he reached the goal
				stopGoal(); // still force goal to actually stop, otherwise NPC is stuck there
				return true;
			}
			// just walking ; maybe stop if players aren't nearby anymore
			if (!playersAreGood(players)) {
				stopGoal();
				// maybe notify
				if (waitForPlayersNotify != null) {
					waitForPlayersNotify.sendAll(players, replacer);
					lastWaitNotify = System.currentTimeMillis();
				}
			}
		}
		// not walking ; maybe start if players are good
		else if (playersAreGood(players)) {
			startGoal();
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

}