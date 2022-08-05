package com.guillaumevdn.questcreator.lib.quest.call;

/**
 * @author GuillaumeVDN
 */
public enum QuestCallResultQuest {

	// ----- values
	NONE,
	INVALID_TIMER_THREAD,
	THREAD_ISSUE,
	TIME_LIMIT_REACHED(QuestCallResultType.FAIL),
	PROGRESSED(QuestCallResultType.AFFECTED),
	COMPLETED(QuestCallResultType.COMPLETE)
	;

	private QuestCallResultType type;

	QuestCallResultQuest() {
		this(QuestCallResultType.NONE);
	}

	QuestCallResultQuest(QuestCallResultType type) {
		this.type = type;
	}

	// ----- get
	public QuestCallResultType getType() {
		return type;
	}

}
