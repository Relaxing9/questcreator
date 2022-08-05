package com.guillaumevdn.questcreator.lib.quest.call;

/**
 * @author GuillaumeVDN
 */
public enum QuestCallResultBranch {

	// ----- values
	NONE,
	INVALID_WAITING_TIME_NOT_TIMER_CALL,
	INVALID_WAITING_TIME,
	INVALID_TIMER_THREAD,
	TIME_LIMIT_REACHED(QuestCallResultType.FAIL),
	PROGRESSED(QuestCallResultType.AFFECTED),
	COMPLETED(QuestCallResultType.COMPLETE)
	;
	
	private QuestCallResultType type;

	QuestCallResultBranch() {
		this(QuestCallResultType.NONE);
	}

	QuestCallResultBranch(QuestCallResultType type) {
		this.type = type;
	}

	// ----- get
	public QuestCallResultType getType() {
		return type;
	}

	public boolean isAtLeast(QuestCallResultBranch other) {
		return other.ordinal() >= this.ordinal();
	}

}
