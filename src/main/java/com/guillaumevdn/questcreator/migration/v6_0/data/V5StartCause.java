package com.guillaumevdn.questcreator.migration.v6_0.data;

import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;

public enum V5StartCause {

	// ----- command
	COMMAND(QuestStartCause.COMMAND),
	COMMAND_ADMIN(QuestStartCause.COMMAND),
	// ----- player related
	CHAT_CLICK(QuestStartCause.COMMAND),
	GUI_CLICK(QuestStartCause.GUI),
	NPC_INTERACT(QuestStartCause.ACTIVATOR_PHYSICAL),
	BLOCK_INTERACT(QuestStartCause.ACTIVATOR_PHYSICAL),
	ENTITY_INTERACT(QuestStartCause.ACTIVATOR_PHYSICAL),
	// ----- automatic
	AUTO_START(QuestStartCause.ACTIVATOR_AUTO),
	POOL_START(QuestStartCause.ACTIVATOR_AUTO),
	GOTO_START(QuestStartCause.GOTO),
	// ----- other plugin
	PLUGIN(QuestStartCause.PLUGIN);

	private QuestStartCause mapping;

	V5StartCause(QuestStartCause mapping) {
		this.mapping = mapping;
	}

	public QuestStartCause getMapping() {
		return mapping;
	}

}
