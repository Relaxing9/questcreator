package com.guillaumevdn.questcreator.task.activator;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.questcreator.lib.queue.QueueUtils;

/**
 * @author GuillaumeVDN
 */
public class QuestQueueStartTask implements ThrowableRunnable {

	@Override
	public void run() {
		QueueUtils.attemptStart();
	}

}
