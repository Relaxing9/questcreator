package com.guillaumevdn.questcreator.task.quest;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public class GPSUpdateTask implements ThrowableRunnable {

	@Override
	public void run() {
		PlayerUtils.getOnline().forEach(player -> {
			QuestUtilsFlow.updateGPSCompass(player);
		});
	}

}
