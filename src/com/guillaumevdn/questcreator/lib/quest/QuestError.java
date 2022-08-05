package com.guillaumevdn.questcreator.lib.quest;

/**
 * @author GuillaumeVDN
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
