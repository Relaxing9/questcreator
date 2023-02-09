package com.guillaumevdn.questcreator.task.display;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public class ProgressNotifyLoopTitleTask implements ThrowableRunnable {

	@Override
	public void run() {
		PlayerUtils.getOnline().forEach(player -> QuestUtilsFlow.sendTitleLoop(player, null));
	}

}
