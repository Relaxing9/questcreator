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

public class ParticlesUpdateTask114 extends BukkitRunnable {

	@Override
	public void run() {
		// get npcs locations first (synchronously, because of https://gitlab.com/GuillaumeVDN/questcreator/issues/118)
		final Map<Player, Map<Activator, Location>> baseLocations = new HashMap<Player, Map<Activator, Location>>();
		for (Activator activator : QuestCreator.inst().getModuleManager().getActivators().values()) {
			if (activator.getLastData().getLastError() == null && activator instanceof ParticleAssignable) {
				for (Player player : Utils.getOnlinePlayers()) {
					Location calculated = ((ParticleAssignable) activator).calculateParticlesBaseLocation(player);
					if (calculated != null) {
						Map<Activator, Location> map = baseLocations.get(player);
						if (map == null) baseLocations.put(player, map = new HashMap<Activator, Location>());
						map.put(activator, calculated);
					}
				}
			}
		}

		// calculate particles (asynchronously)
		new BukkitRunnable() {
			@Override
			public void run() {
				final Map<Player, Map<Location, ParticleManager.Type>> particles = new HashMap<Player, Map<Location, ParticleManager.Type>>();
				for (Player player : baseLocations.keySet()) {
					Map<Activator, Location> activators = baseLocations.get(player);
					for (Activator activator : activators.keySet()) {
						Map<Location, ParticleManager.Type> calculated = ((ParticleAssignable) activator).calculateParticles(player, activators.get(activator));
						if (calculated != null) {
							Map<Location, ParticleManager.Type> contains = particles.get(player);
							if (contains == null) particles.put(player, contains = calculated);
							else contains.putAll(calculated);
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
		}.runTaskAsynchronously(QuestCreator.inst());
	}

}
