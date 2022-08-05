package com.guillaumevdn.questcreator.task.activator;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;

/**
 * @author GuillaumeVDN
 */
public class QuestAutoStartTask implements ThrowableRunnable {

	@Override
	public void run() {
		PlayerUtils.getOnline().forEach(player -> QuestUtilsFlowStart.autoStartQuests(player));
	}

}
