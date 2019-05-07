package com.guillaumevdn.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;

public class QuestsStartTask extends BukkitRunnable {

	@Override
	public void run() {
		// auto start quests
		for (Player pl : Utils.getOnlinePlayers()) {
			QuestCreator.inst().getQuestManager().autoStartQuests(pl);
		}
	
	}

}
