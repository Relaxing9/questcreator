package com.guillaumevdn.questcreator.module.activator;

import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.versioncompat.particle.ParticleManager;

public interface ParticleAssignable {

	public void displayParticles(Player player);
	public Map<Location, ParticleManager.Type> calculateParticles(Player player);

}
