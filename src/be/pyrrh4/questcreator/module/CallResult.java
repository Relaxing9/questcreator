package be.pyrrh4.questcreator.module;

public enum CallResult {

	// values
	NONE,
	PROGRESS,
	COMPLETE;

	// methods
	public boolean isAtLeast(CallResult other) {
		return ordinal() >= other.ordinal();
	}

}
