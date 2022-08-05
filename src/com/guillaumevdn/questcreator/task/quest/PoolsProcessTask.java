package com.guillaumevdn.questcreator.task.quest;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.questcreator.lib.pool.PoolUtils;

/**
 * @author GuillaumeVDN
 */
public class PoolsProcessTask implements ThrowableRunnable {

	@Override
	public void run() {
		PlayerUtils.getOnline().forEach(player -> PoolUtils.attemptProcessAll(player));
	}

}
