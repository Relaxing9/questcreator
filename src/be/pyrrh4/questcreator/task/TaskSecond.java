package be.pyrrh4.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.activator.Activator;
import be.pyrrh4.questcreator.module.activator.ParticleAssignable;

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
