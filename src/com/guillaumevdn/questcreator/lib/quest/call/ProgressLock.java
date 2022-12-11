package com.guillaumevdn.questcreator.lib.quest.call;

import org.bukkit.Bukkit;

import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * Inspired from https://stackoverflow.com/questions/39437411/java-priority-in-semaphore
 */
public final class ProgressLock {

	private boolean locked;
	private boolean mainThreadWaiting;
	private String currentHoldingThread = null;

	private int failedMainThreadAttempts = 0;

	public synchronized void tryLock() throws InterruptedException, ProgressLockMainThreadError {
		// main thread : prioritize
		if (Bukkit.isPrimaryThread()) {
			mainThreadWaiting = true;
			if (locked) {
				wait(ConfigQC.progressLockMaxWaitMainThreadMillis);  // wait for maximum x% of a tick
				if (locked) {
					// the lock is held, we'll wait for the holding thread to finish its work and try again on next timer call
					// here, mainThreadWaiting is still true, so that new async threads have to wait before processing their things
					// this hopefully will avoid the main thread trying and failing indefinitely
					throw new ProgressLockMainThreadError(currentHoldingThread, ++failedMainThreadAttempts);
				}
			}
			locked = true;
			mainThreadWaiting = false;
			failedMainThreadAttempts = 0;
			currentHoldingThread = "MAIN (" + Thread.currentThread().getName() + ")";
			return;
		}
		// other thread
		else {
			while (locked || mainThreadWaiting) {
				wait(ConfigQC.progressLockMaxWaitAsyncThreadMillis);
				if (!QuestCreator.inst().isEnabled()) {
					throw new InterruptedException("plugin is disabled");
				}
			}
			locked = true;
			currentHoldingThread = Thread.currentThread().getName();
		}
	}

	public synchronized void unlock() {
		locked = false;
		notifyAll();
	}

}
