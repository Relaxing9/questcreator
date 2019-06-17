package com.guillaumevdn.questcreator.module.activator;

import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.versioncompat.particle.ParticleManager;

public interface ParticleAssignable {

	public Location calculateParticlesBaseLocation(Player player);
	public Map<Location, ParticleManager.Type> calculateParticles(Player player, Location location);
	// I'll admit that this system is fucked - future me, please forgive me for my sins

}
