package be.pyrrh4.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.util.StopCause;

public class TaskMinute extends BukkitRunnable {

	@Override
	public void run() {
		// cancel inactive quests
		long inactivityCancelDelay = QuestCreator.inst().getConfiguration().getLong("cancel_delay", 0L) * 60L * 1000L;
		if (inactivityCancelDelay > 0) {
			for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {
				if (!quest.isPaused()) {
					long delay = System.currentTimeMillis() - quest.getLastUpdate();// TODO : add a "pauseTime" field in Quest, so the quest pause time isn't counted in the limit
					// was inactive for more than the allowed delay so stop it
					if (delay >= inactivityCancelDelay) {
						QCLocale.MSG_QUESTCREATOR_QUESTENDINACTIVE.send(PCUser.getOnlinePlayers(quest.getUsers()), "{quest}", quest.getModel().getName(quest.getLeader().getPlayer()), "{time}", Utils.formatDurationMillis(delay));
						quest.stop(StopCause.EXPIRED, false, false, true);
					}
				}
			}
		}

		// quest queues
		QuestCreator.inst().getData().getQuestQueue().startQuestQueues();

		// auto start quests
		for (Player pl : Utils.getOnlinePlayers()) {
			QuestCreator.inst().getQuestManager().autoStartQuests(pl);
		}
	}

}
