package com.guillaumevdn.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ParticleAssignable;

import com.guillaumevdn.gcore.lib.util.Utils;

public class TaskSecond extends BukkitRunnable {

	@Override
	public void run() {
		// npcs
		if (QuestCreator.inst().getIntegrationCitizens() != null) {
			QuestCreator.inst().getIntegrationCitizens().cleanupNpcGoals(false);
		}
		// update quests with timer
		QuestCreator.inst().getQuestManager().check(null);
		// camera mode
		for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {
			quest.updateCameraModeLocations();
		}
		// actionbar
		for (Player player : Utils.getOnlinePlayers()) {
			Quest toSend = QuestCreator.inst().getQuestManager().getActionbarQuest(player);
			if (toSend != null) {
				toSend.sendActionbar(Utils.asList(player));
			}
		}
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
