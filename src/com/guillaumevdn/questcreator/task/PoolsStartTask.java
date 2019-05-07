package com.guillaumevdn.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;

public class PoolsStartTask extends BukkitRunnable {

	@Override
	public void run() {
		// auto start pools
		for (Player pl : Utils.getOnlinePlayers()) {
			QuestCreator.inst().getQuestManager().autoStartPools(pl);
		}
	}

}
