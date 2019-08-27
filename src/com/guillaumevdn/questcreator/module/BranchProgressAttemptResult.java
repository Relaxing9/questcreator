package com.guillaumevdn.questcreator.module;

public enum BranchProgressAttemptResult {

	// values
	NONE,
	PROGRESS,
	COMPLETE;

	// methods
	public boolean isAtLeast(BranchProgressAttemptResult other) {
		return ordinal() >= other.ordinal();
	}

}
