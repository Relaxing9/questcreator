package com.guillaumevdn.questcreator.task;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.versioncompat.particle.ParticleManager;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ParticleAssignable;

public class ParticlesUpdateTask extends BukkitRunnable {

	@Override
	public void run() {
		// calculate particles (asynchronously)
		final Map<Player, Map<Location, ParticleManager.Type>> particles = new HashMap<Player, Map<Location, ParticleManager.Type>>();
		for (Activator activator : QuestCreator.inst().getModuleManager().getActivators().values()) {
			if (activator.getLastData().getLastError() == null && activator instanceof ParticleAssignable) {
				for (Player player : Utils.getOnlinePlayers()) {
					Location location = ((ParticleAssignable) activator).calculateParticlesBaseLocation(player);
					if (location != null) {
						Map<Location, ParticleManager.Type> calculated = ((ParticleAssignable) activator).calculateParticles(player, location);
						if (calculated != null) {
							Map<Location, ParticleManager.Type> contains = particles.get(player);
							if (contains == null) particles.put(player, contains = calculated);
							else contains.putAll(calculated);
						}
					}
				}
			}
		}

		// show particles (synchronously)
		new BukkitRunnable() {
			@Override
			public void run() {
				for (Player player : particles.keySet()) {
					Map<Location, ParticleManager.Type> toDisplay = particles.get(player);
					for (Location location : toDisplay.keySet()) {
						ParticleManager.INSTANCE.send(toDisplay.get(location), location, 0f, 1, player);
					}
				}
			}
		}.runTask(QuestCreator.inst());
	}

}
