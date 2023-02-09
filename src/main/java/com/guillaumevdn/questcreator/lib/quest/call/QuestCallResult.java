package com.guillaumevdn.questcreator.lib.quest.call;

/**
 * @author GuillaumeVDN
 */
public enum QuestCallResult {

	// ----- values
	NONE,
	INVALID_WAITING_TIME_NOT_TIMER_CALL,
	INVALID_WAITING_TIME,
	TIME_LIMIT_REACHED(QuestCallResultType.FAIL),
	PROGRESSED(QuestCallResultType.AFFECTED),
	COMPLETED(QuestCallResultType.COMPLETE)
	;

	
	private QuestCallResultType type;

	QuestCallResult() {
		this(QuestCallResultType.NONE);
	}

	QuestCallResult(QuestCallResultType type) {
		this.type = type;
	}

	// ----- get
	public QuestCallResultType getType() {
		return type;
	}

	public boolean isAtLeast(QuestCallResult other) {
		return other.ordinal() >= this.ordinal();
	}

}
