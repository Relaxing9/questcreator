package com.guillaumevdn.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.StopCause;

public class TaskMinute extends BukkitRunnable {

	@Override
	public void run() {
		// cancel inactive quests
		long inactivityCancelDelay = QuestCreator.inst().getConfiguration().getLong("cancel_delay", 0L) * 60L * 1000L;
		if (inactivityCancelDelay > 0) {
			for (Quest quest : Utils.asList(QuestCreator.inst().getData().getQuests().getAll().values())) {
				if (!quest.isPaused()) {
					long delay = System.currentTimeMillis() - quest.getLastUpdate();// TODO : add a "pauseTime" field in Quest, so the quest pause time isn't counted in the limit
					// was inactive for more than the allowed delay so stop it
					if (delay >= inactivityCancelDelay) {
						QCLocale.MSG_QUESTCREATOR_QUESTENDINACTIVE.send(UserInfo.getOnlinePlayers(quest.getUsers()), "{quest}", quest.getModel().getName(quest.getLeader().toPlayer()), "{time}", Utils.formatDurationMillis(delay));
						quest.stop(StopCause.EXPIRED, false, false, true);
					}
				}
			}
		}

		// quest queues
		QuestCreator.inst().getData().getQuestQueue().startQuestQueues();

		// for players
		for (Player pl : Utils.getOnlinePlayers()) {
			// auto start quests
			QuestCreator.inst().getQuestManager().autoStartQuests(pl);
			// auto start pools
			QuestCreator.inst().getQuestManager().autoStartPools(pl);
		}
	}

}
