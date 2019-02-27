package be.pyrrh4.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.category.Category;

public class TaskSecond extends BukkitRunnable {

	@Override
	public void run() {
		// npcs
		if (QuestCreator.inst().getIntegrationCitizens() != null) {
			QuestCreator.inst().getIntegrationCitizens().cleanupNpcGoals(false);
		}
		// update quests with timer
		QuestCreator.inst().getQuestManager().check(null);
		// update category timers
		for (Category category : QuestCreator.inst().getModelManager().getCategories().values()) {
			if (category.loadResult().getError() != null) {
				continue;
			}
			category.updateTimer();
		}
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
	}

}
