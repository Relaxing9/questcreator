package com.guillaumevdn.questcreator.task;

import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.questcreator.QuestCreator;

public class CitizensGoalsCleanupTask extends BukkitRunnable {

	@Override
	public void run() {
		// cleanup npc goals
		if (QuestCreator.inst().getIntegrationCitizens() != null) {
			QuestCreator.inst().getIntegrationCitizens().cleanupNpcGoals(false);
		}
	}

}
