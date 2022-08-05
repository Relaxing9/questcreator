package com.guillaumevdn.questcreator.lib.quest.call;

/**
 * @author GuillaumeVDN
 */
public enum QuestCallResultType {

	// ----- values
	NONE,
	AFFECTED,
	COMPLETE,
	FAIL;

	// ----- get
	public boolean isAtLeast(QuestCallResultType other) {
		return ordinal() >= other.ordinal();
	}

	public boolean isSuccessfullyAffected() {
		return equals(AFFECTED) || equals(COMPLETE);
	}

}
