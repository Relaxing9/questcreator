package com.guillaumevdn.questcreator.task.display;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public class ProgressNotifyLoopActionbarTask implements ThrowableRunnable {

	@Override
	public void run() {
		PlayerUtils.getOnline().forEach(player -> QuestUtilsFlow.sendActionbarLoop(player, null));
	}

}
