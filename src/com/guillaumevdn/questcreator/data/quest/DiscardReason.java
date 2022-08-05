package com.guillaumevdn.questcreator.data.quest;

/**
 * @author GuillaumeVDN
 */
public enum DiscardReason {

	DISCARDED_BY_BOARD(true),  // more than likely invalid json
	INVALID_MODEL(false),  // model is invalid and quest was stopped
	LEADER_OFFLINE(false),  // the quest was fetched because of a coop player, but the leader isn't connected although required

	BUNGEE_IGNORE_INVALID_MODEL(false),  // model is invalid but we're ignoring it because of bungeecord
	;

	private boolean mustClean;

	DiscardReason(boolean mustClean) {
		this.mustClean = mustClean;
	}

	public boolean mustClean() {
		return mustClean;
	}

}
