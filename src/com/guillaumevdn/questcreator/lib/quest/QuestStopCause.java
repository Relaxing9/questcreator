package com.guillaumevdn.questcreator.lib.quest;

/**
 * @author GuillaumeVDN
 */
public enum QuestStopCause {

	INVALID_LEADER,
	INVALID_MODEL,
	INVALID_BRANCH,
	INVALID_OBJECT,
	INVALID_NO_BRANCHES,

	TIME_LIMIT_REACHED,
	INACTIVE_CANCEL,

	GOTO,
	POOL,
	COOP_LEAVE, // for history purposes

	COMMAND,
	ACTIVATOR,
	GUI,
	DIALOG_RESET,

	FUNCTIONAL_ERROR,
	PLUGIN;

}
