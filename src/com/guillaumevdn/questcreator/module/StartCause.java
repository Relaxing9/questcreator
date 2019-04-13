package com.guillaumevdn.questcreator.module;

public enum StartCause {

	// command
	COMMAND,
	COMMAND_ADMIN,
	// player related
	CHAT_CLICK,
	GUI_CLICK,
	NPC_INTERACT,
	BLOCK_INTERACT,
	ENTITY_INTERACT,
	// automatic
	AUTO_START,
	POOL_START,
	// other plugin
	PLUGIN;

}
