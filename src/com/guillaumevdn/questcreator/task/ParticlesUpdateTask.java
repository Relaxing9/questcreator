package com.guillaumevdn.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ParticleAssignable;

public class ParticlesUpdateTask extends BukkitRunnable {

	@Override
	public void run() {
		// show activators particles
		for (Activator activator : QuestCreator.inst().getModuleManager().getActivators().values()) {
			if (activator.getLastData().getLastError() == null && activator instanceof ParticleAssignable) {
				for (Player player : Utils.getOnlinePlayers()) {
					((ParticleAssignable) activator).displayParticles(player);
				}
			}
		}
	}

}
