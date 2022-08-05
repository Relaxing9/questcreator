package com.guillaumevdn.questcreator.lib.quest.call;

/**
 * @author GuillaumeVDN
 */
public class ProgressLockMainThreadError extends Error {

	private static final long serialVersionUID = -159290071628504963L;

	private String currentHoldingThread;
	private int failedAttempts;

	public ProgressLockMainThreadError(String currentHoldingThread, int failedAttempts) {
		this.currentHoldingThread = currentHoldingThread;
		this.failedAttempts = failedAttempts;
	}

	public String getCurrentHoldingThread() {
		return currentHoldingThread;
	}

	public int getFailedAttempts() {
		return failedAttempts;
	}

}
