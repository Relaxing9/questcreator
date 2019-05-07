package com.guillaumevdn.questcreator.task;

import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.questcreator.QuestCreator;

public class QuestQueuesStartTask extends BukkitRunnable {

	@Override
	public void run() {
		// start quest queues
		QuestCreator.inst().getData().getQuestQueue().startQuestQueues();
	}

}
