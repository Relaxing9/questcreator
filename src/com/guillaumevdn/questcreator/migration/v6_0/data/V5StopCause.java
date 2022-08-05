package com.guillaumevdn.questcreator.migration.v6_0.data;

import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;

public enum V5StopCause {

	// ----- regular end
	END_SUCCESS(QuestStopCause.GOTO),
	END_FAIL(QuestStopCause.GOTO),
	// ----- command
	COMMAND(QuestStopCause.COMMAND),
	COMMAND_ADMIN(QuestStopCause.COMMAND),
	// ----- player related
	EXPIRED(QuestStopCause.INACTIVE_CANCEL),
	TIME_LIMIT(QuestStopCause.TIME_LIMIT_REACHED),
	EPHEMERIAL(QuestStopCause.INACTIVE_CANCEL),
	// ----- changed something
	EDITOR_CHANGES(QuestStopCause.PLUGIN),
	DATA_PROFILE_CHANGE(QuestStopCause.PLUGIN),
	// ----- cancel
	NPC_CANCEL(QuestStopCause.ACTIVATOR),
	ENTITY_CANCEL(QuestStopCause.ACTIVATOR),
	BLOCK_CANCEL(QuestStopCause.ACTIVATOR),
	GUI_CANCEL(QuestStopCause.ACTIVATOR),
	POOL_CANCEL(QuestStopCause.POOL),
	GOTO_CANCEL(QuestStopCause.GOTO),
	ACTION_CANCEL(QuestStopCause.GOTO),
	// ----- invalid
	INVALID_NO_BRANCHES(QuestStopCause.INVALID_NO_BRANCHES),
	INVALID_MODEL(QuestStopCause.INVALID_MODEL),
	INVALID_BRANCH(QuestStopCause.INVALID_BRANCH),
	INVALID_OBJECT(QuestStopCause.INVALID_OBJECT),
	// ----- other plugin
	PLUGIN(QuestStopCause.PLUGIN);

	private QuestStopCause mapping;

	V5StopCause(QuestStopCause mapping) {
		this.mapping = mapping;
	}

	public QuestStopCause getMapping() {
		return mapping;
	}

}
