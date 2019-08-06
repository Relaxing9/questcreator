package com.guillaumevdn.questcreator.task;

import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class CameraModeTask extends BukkitRunnable {

	@Override
	public void run() {
		// camera mode
		for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {
			quest.updateCameraModeLocations();
		}
	}

}
