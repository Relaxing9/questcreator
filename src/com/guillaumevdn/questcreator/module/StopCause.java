package com.guillaumevdn.questcreator.module;

public enum StopCause {

	// regular end
	END_SUCCESS,
	END_FAIL,
	// command
	COMMAND,
	COMMAND_ADMIN,
	// player related
	EXPIRED,
	TIME_LIMIT,
	EPHEMERIAL,
	// changed something
	EDITOR_CHANGES,
	DATA_PROFILE_CHANGE,
	// cancel
	NPC_CANCEL,
	ENTITY_CANCEL,
	BLOCK_CANCEL,
	GUI_CANCEL,
	POOL_CANCEL,
	GOTO_CANCEL,
	// invalid
	INVALID_NO_BRANCHES,
	INVALID_MODEL,
	INVALID_BRANCH,
	INVALID_OBJECT,
	// other plugin
	PLUGIN;

}
