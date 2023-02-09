package com.guillaumevdn.questcreator.lib.quest;

/**
 * @author GuillaumeVDN
 */
public enum PreconditionsContext {

	CHECK_ACTIVATOR_STATUS(
			false, /* allowQueue */
			true, /* checkQuestMaxInstances */
			true, /* checkPlayerAlreadyActive */
			true, /* checkPlayerMaxCompletions */
			true, /* checkPlayerMaxQuests */
			true, /* checkPlayerCooldown */
			true, /* checkGroupMaxInstances */
			true, /* checkGroupExecutionOrder */
			true, /* checkGroupStartConditions */
			false, /* checkPlayerCount */
			true, /* checkPlayerTokens */
			true, /* checkPlayerPermission */
			true, /* checkPlayerWorld */
			true /* checkStartConditions */
			),
	CHECK_QUEST_STATUS(
			false, /* allowQueue */
			true, /* checkQuestMaxInstances */
			true, /* checkPlayerAlreadyActive */
			true, /* checkPlayerMaxCompletions */
			true, /* checkPlayerMaxQuests */
			true, /* checkPlayerCooldown */
			true, /* checkGroupMaxInstances */
			true, /* checkGroupExecutionOrder */
			true, /* checkGroupStartConditions */
			false, /* checkPlayerCount */
			true, /* checkPlayerTokens */
			true, /* checkPlayerPermission */
			true, /* checkPlayerWorld */
			true /* checkStartConditions */
			),
	CHECK_IF_CAN_ACTIVATOR_AUTO_START(
			false, /* allowQueue */
			true, /* checkQuestMaxInstances */
			true, /* checkPlayerAlreadyActive */
			true, /* checkPlayerMaxCompletions */
			true, /* checkPlayerMaxQuests */
			true, /* checkPlayerCooldown */
			true, /* checkGroupMaxInstances */
			true, /* checkGroupExecutionOrder */
			true, /* checkGroupStartConditions */
			true, /* checkPlayerCount */
			true, /* checkPlayerTokens */
			true, /* checkPlayerPermission */
			true, /* checkPlayerWorld */
			true /* checkStartConditions */
			),
	CHECK_IF_CAN_START_OR_QUEUE(  // generic check to see if we can start/queue the quest, or not
			true, /* allowQueue */
			true, /* checkQuestMaxInstances */
			true, /* checkPlayerAlreadyActive */
			true, /* checkPlayerMaxCompletions */
			true, /* checkPlayerMaxQuests */
			true, /* checkPlayerCooldown */
			true, /* checkGroupMaxInstances */
			true, /* checkGroupExecutionOrder */
			true, /* checkGroupStartConditions */
			true, /* checkPlayerCount */
			true, /* checkPlayerTokens */
			true, /* checkPlayerPermission */
			true, /* checkPlayerWorld */
			true /* checkStartConditions */
			),
	CHECK_IF_CAN_INIT_COOP(  // generic check to see if we can init a coop quest quest, or not
			false, /* allowQueue */
			true, /* checkQuestMaxInstances */
			true, /* checkPlayerAlreadyActive */
			true, /* checkPlayerMaxCompletions */
			true, /* checkPlayerMaxQuests */
			true, /* checkPlayerCooldown */
			true, /* checkGroupMaxInstances */
			true, /* checkGroupExecutionOrder */
			true, /* checkGroupStartConditions */
			false, /* checkPlayerCount */
			true, /* checkPlayerTokens */
			true, /* checkPlayerPermission */
			true, /* checkPlayerWorld */
			true /* checkStartConditions */
			),

	// ----- queue
	CHECK_IF_MUST_START_OR_QUEUE(  // check if the quest must be started or queued (nothing else) ; at this point, we're supposed to have checked the rest already
			true, /* allowQueue */
			true, /* checkQuestMaxInstances */
			false, /* checkPlayerAlreadyActive */
			false, /* checkPlayerMaxCompletions */
			false, /* checkPlayerMaxQuests */
			false, /* checkPlayerCooldown */
			false, /* checkGroupMaxInstances */
			false, /* checkGroupExecutionOrder */
			false, /* checkGroupStartConditions */
			false, /* checkPlayerCount */
			false, /* checkPlayerTokens */
			false, /* checkPlayerPermission */
			false, /* checkPlayerWorld */
			false /* checkStartConditions */
			),
	CHECK_IF_MUST_START_FROM_QUEUE(  // check if the max quest instances are good for a start
			false, /* allowQueue */
			true, /* checkQuestMaxInstances */
			false, /* checkPlayerAlreadyActive */
			false, /* checkPlayerMaxCompletions */
			false, /* checkPlayerMaxQuests */
			false, /* checkPlayerCooldown */
			false, /* checkGroupMaxInstances */
			false, /* checkGroupExecutionOrder */
			false, /* checkGroupStartConditions */
			false, /* checkPlayerCount */
			false, /* checkPlayerTokens */
			false, /* checkPlayerPermission */
			false, /* checkPlayerWorld */
			false /* checkStartConditions */
			),
	CHECK_IF_CAN_START_FROM_QUEUE(  // if the max quest instances are good for a start, check if can actually start (otherwise it'll be added to the end of queue again)
			false, /* allowQueue */
			false, /* checkQuestMaxInstances */
			true, /* checkPlayerAlreadyActive */
			true, /* checkPlayerMaxCompletions */
			true, /* checkPlayerMaxQuests */
			true, /* checkPlayerCooldown */
			true, /* checkGroupMaxInstances */
			true, /* checkGroupExecutionOrder */
			true, /* checkGroupStartConditions */
			true, /* checkPlayerCount */
			true, /* checkPlayerTokens */
			true, /* checkPlayerPermission */
			true, /* checkPlayerWorld */
			true /* checkStartConditions */
			),
	;

	private boolean allowQueue, checkQuestMaxInstances, checkPlayerAlreadyActive, checkPlayerMaxCompletions, checkPlayerMaxQuests, checkPlayerCooldown, checkGroupMaxInstances, checkGroupExecutionOrder, checkGroupStartConditions, checkPlayerCount, checkPlayerTokens, checkPlayerPermission, checkPlayerWorld, checkStartConditions;

	private PreconditionsContext(boolean allowQueue, boolean checkQuestMaxInstances, boolean checkPlayerAlreadyActive, boolean checkPlayerMaxCompletions, boolean checkPlayerMaxQuests, boolean checkPlayerCooldown, boolean checkGroupMaxInstances, boolean checkGroupExecutionOrder, boolean checkGroupStartConditions, boolean checkPlayerCount, boolean checkPlayerTokens, boolean checkPlayerPermission, boolean checkPlayerWorld, boolean checkStartConditions) {
		this.allowQueue = allowQueue;
		this.checkQuestMaxInstances = checkQuestMaxInstances;
		this.checkPlayerAlreadyActive = checkPlayerAlreadyActive;
		this.checkPlayerMaxCompletions = checkPlayerMaxCompletions;
		this.checkPlayerMaxQuests = checkPlayerMaxQuests;
		this.checkPlayerCooldown = checkPlayerCooldown;
		this.checkGroupMaxInstances = checkGroupMaxInstances;
		this.checkGroupExecutionOrder = checkGroupExecutionOrder;
		this.checkGroupStartConditions = checkGroupStartConditions;
		this.checkPlayerCount = checkPlayerCount;
		this.checkPlayerTokens = checkPlayerTokens;
		this.checkPlayerPermission = checkPlayerPermission;
		this.checkPlayerWorld = checkPlayerWorld;
		this.checkStartConditions = checkStartConditions;
	}

	// ----- get
	public boolean allowQueue() {
		return allowQueue;
	}

	public boolean checkQuestMaxInstances() {
		return checkQuestMaxInstances;
	}

	public boolean checkPlayerAlreadyActive() {
		return checkPlayerAlreadyActive;
	}

	public boolean checkPlayerMaxCompletions() {
		return checkPlayerMaxCompletions;
	}

	public boolean checkPlayerMaxQuests() {
		return checkPlayerMaxQuests;
	}

	public boolean checkPlayerCooldown() {
		return checkPlayerCooldown;
	}

	public boolean checkGroupMaxInstances() {
		return checkGroupMaxInstances;
	}

	public boolean checkGroupExecutionOrder() {
		return checkGroupExecutionOrder;
	}

	public boolean checkGroupStartConditions() {
		return checkGroupStartConditions;
	}

	public boolean checkPlayerCount() {
		return checkPlayerCount;
	}

	public boolean checkPlayerTokens() {
		return checkPlayerTokens;
	}

	public boolean checkPlayerPermission() {
		return checkPlayerPermission;
	}

	public boolean checkPlayerWorld() {
		return checkPlayerWorld;
	}

	public boolean checkStartConditions() {
		return checkStartConditions;
	}

}
