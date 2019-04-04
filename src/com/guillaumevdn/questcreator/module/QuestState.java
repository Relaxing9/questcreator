package com.guillaumevdn.questcreator.module;

public enum QuestState {

	RUNNING(true),
	PAUSED(false),
	ENDED(false);

	// base
	private boolean active;

	private QuestState(boolean active) {
		this.active = active;
	}

	// get
	public boolean isActive() {
		return active;
	}

}
