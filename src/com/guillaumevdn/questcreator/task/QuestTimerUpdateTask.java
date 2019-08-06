package com.guillaumevdn.questcreator.task;

import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.questcreator.QuestCreator;

public class QuestTimerUpdateTask extends BukkitRunnable {

	@Override
	public void run() {
		// update quests with timer
		QuestCreator.inst().getQuestManager().progressAttemptTimer(null);
	}

}
