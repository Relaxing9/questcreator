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
		//Bukkit.getLogger().info("[QCDEBUG] START -------------------------------------------------");
		//long start = System.currentTimeMillis();
		//Bukkit.getLogger().info("[QCDEBUG] Starting particles update task run at ms " + start);
		//Bukkit.getLogger().info("[QCDEBUG] Processing " + QuestCreator.inst().getModuleManager().getActivators().size() + " activators");
		
		// show activators particles
		for (Activator activator : QuestCreator.inst().getModuleManager().getActivators().values()) {
			//Bukkit.getLogger().info("[QCDEBUG] Processing activator " + activator.getId() + ", ms " + System.currentTimeMillis() + " (" + (System.currentTimeMillis() - start) + " ms after start)");
			if (activator.getLastData().getLastError() == null && activator instanceof ParticleAssignable) {
				for (Player player : Utils.getOnlinePlayers()) {
					//Bukkit.getLogger().info("[QCDEBUG] Processing player " + player.getName() + ", ms " + System.currentTimeMillis() + " (" + (System.currentTimeMillis() - start) + " ms after start)");
					((ParticleAssignable) activator).displayParticles(player);
				}
			}
		}
		
		//Bukkit.getLogger().info("[QCDEBUG] Ended particles update task run at ms " + System.currentTimeMillis() + " (" + (System.currentTimeMillis() - start) + " ms after start)");
		//Bukkit.getLogger().info("[QCDEBUG] ------------------------------------------------- END");

		/*// async calculation
		final Map<Player, List<Pair<Location, ParticleManager.Type>>> toSend = new HashMap<Player, List<Pair<Location, ParticleManager.Type>>>();
		for (Player player : Utils.getOnlinePlayers()) {
			List<Pair<Location, ParticleManager.Type>> list = new ArrayList<Pair<Location, ParticleManager.Type>>();
			for (Activator activator : QuestCreator.inst().getModuleManager().getActivators().values()) {
				if (activator.getLastData().getLastError() == null && activator instanceof ParticleAssignable) {
					Pair<Location, ParticleManager.Type> result = ((ParticleAssignable) activator).calculate(player);
					if (result != null) {
						list.add(result);
					}
				}
			}
			if (!list.isEmpty()) {
				toSend.put(player, list);
			}
		}
		// send synchronously
		new BukkitRunnable() {
			@Override
			public void run() {
				for (Player player : toSend.keySet()) {
					for (Pair<Location, ParticleManager.Type> effect : toSend.get(player)) {
						ParticleManager.INSTANCE.send(effect.getB(), effect.getA(), 0f, 1, player);
					}
				}
			}
		}.runTask(QuestCreator.inst());*/
	}

}
