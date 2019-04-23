package com.guillaumevdn.questcreator.integration.citizens;

import org.bukkit.Location;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import com.guillaumevdn.gcore.lib.util.Utils;

import net.citizensnpcs.api.ai.goals.MoveToGoal;
import net.citizensnpcs.api.npc.NPC;

public class NpcCustomMoveToGoal extends MoveToGoal implements NpcCustomGoal {

	private NPC npc;
	private Location target;

	public NpcCustomMoveToGoal(NPC npc, Location target) {
		super(npc, target);
		this.npc = npc;
		this.target = target;
	}

	@Override
	public boolean isOver() {
		boolean over = !npc.isSpawned() ? true : Utils.distance(npc.getEntity().getLocation(), target) <= 3.0D;
		return over;
	}

	@Override
	public void forceOver() {
		if (!isOver()) {
			if (npc.isSpawned()) {
				npc.teleport(target, TeleportCause.PLUGIN);
			} else {
				npc.spawn(target);
			}
		}
	}
}
