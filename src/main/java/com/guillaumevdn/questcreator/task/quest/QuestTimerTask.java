package com.guillaumevdn.questcreator.task.quest;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsProgress;

/**
 * @author GuillaumeVDN
 */
public class QuestTimerTask implements ThrowableRunnable {

	private final long taskTicks;
	private long totalTicks = 0L;

	public QuestTimerTask(long taskTicks) {
		this.taskTicks = taskTicks;
	}

	// private long last = System.currentTimeMillis();

	@Override
	public void run() {
		/*
		 * long now = System.currentTimeMillis(); long elapsedTicks = Math.floorDiv(now - last, 50L); last = now;
		 */

		long elapsedTicks = taskTicks; // using the calculation above sometimes rounds it incorrectly, like 18 or 19 instead of 20 ticks, which causes objects
										// requiring %20 ticks to progress like once every minute ; so, use regular ticks, don't care if we lose them

		// add elapsed ticks
		totalTicks += taskTicks;

		// process quests
		WorkerQC.inst().copyQuestsToProcessTimer().forEach(quest -> {
			QuestUtilsProgress.progressAttemptTimer(quest, totalTicks, elapsedTicks);
		});
	}

}
