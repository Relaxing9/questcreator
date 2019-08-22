package com.guillaumevdn.questcreator.module.quest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.guillaumevdn.questcreator.module.ForbiddenActionType;
import com.guillaumevdn.questcreator.module.Goto;

public class ActiveBranchObject {

	// base
	private String objectId;
	private Type type;
	private List<String> objectsIds;
	private boolean groupExecutionOrder;
	private int groupRequiredObjects;

	private int waitingTime = -1;
	private int timeLimit = -1;
	private Goto customGoto = null;
	private boolean conditionsTaken = false;
	private boolean hideChat = false;

	private List<ForbiddenActionType> forbidden = new ArrayList<ForbiddenActionType>();
	private Map<String, ObjectProgression> objectProgression = new HashMap<String, ObjectProgression>();

	public ActiveBranchObject(String objectId, Type type, List<String> objectsIds, boolean groupExecutionOrder, int groupRequiredObjects) {
		this.objectId = objectId;
		this.type = type;
		this.objectsIds = objectsIds;
		this.groupExecutionOrder = groupExecutionOrder;
		this.groupRequiredObjects = groupRequiredObjects;
	}

	ActiveBranchObject() {
	}

	// get
	public String getObjectId() {
		return objectId;
	}

	public Type getType() {
		return type;
	}

	public List<String> getObjectsIds() {
		return objectsIds;
	}

	public int getGroupRequiredObjects() {
		return groupRequiredObjects;
	}

	public boolean isGroupExecutionOrder() {
		return groupExecutionOrder;
	}

	public int getWaitingTime() {
		return waitingTime;
	}

	public int getTimeLimit() {
		return timeLimit;
	}

	public Goto getCustomGoto() {
		return customGoto;
	}

	public boolean isConditionsTaken() {
		return conditionsTaken;
	}

	public List<ForbiddenActionType> getForbidden() {
		return forbidden;
	}

	public Map<String, ObjectProgression> getObjectProgression() {
		return objectProgression;
	}
	
	public boolean isHideChat() {
		return hideChat;
	}

	// set
	public void setWaitingTime(int waitingTime) {
		this.waitingTime = waitingTime;
	}

	public void setTimeLimit(int timeLimit) {
		this.timeLimit = timeLimit;
	}

	public void setCustomGoto(Goto customGoto) {
		this.customGoto = customGoto;
	}

	public void setConditionsTaken(boolean conditionsTaken) {
		this.conditionsTaken = conditionsTaken;
	}

	public void setHideChat(boolean hideChat) {
		this.hideChat = hideChat;
	}
	
	// to string, debug
	@Override
	public String toString() {
		return "object " + objectId + ", type " + type.name() + ", objects " + objectsIds.toString() + ", wait " + waitingTime + ", limit " + timeLimit + ", custom goto " + customGoto;
	}

	// type
	public static enum Type {
		FAKE_SINGLE, GROUP, DIVERGE_PHYSICAL;
	}

}
