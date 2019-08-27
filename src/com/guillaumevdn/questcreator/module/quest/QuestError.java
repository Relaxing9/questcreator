package com.guillaumevdn.questcreator.module.quest;

/**
 * Thrown when some errors related to a quest appear
 */
public class QuestError extends Error {

	private static final long serialVersionUID = 6496777233736987837L;

	public QuestError(String message) {
		super(message);
	}

	public QuestError(String message, Throwable cause) {
		super(message, cause);
	}

}
