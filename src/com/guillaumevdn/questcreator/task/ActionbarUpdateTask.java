package com.guillaumevdn.questcreator.task;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ActionbarUpdateTask extends BukkitRunnable {

	@Override
	public void run() {
		// actionbar
		for (Player player : Utils.getOnlinePlayers()) {
			Quest toSend = QuestCreator.inst().getQuestManager().getActionbarQuest(player);
			if (toSend != null) {
				toSend.sendActionbar(Utils.asList(player));
			}
		}
	}

}
