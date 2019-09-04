package com.guillaumevdn.questcreator.util;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.module.StartCause;

public class QuestAwaitingQueue {

	// base
	private UUID uuid;
	private String modelId;
	private UserInfo leader;
	private List<UserInfo> coopPlayers;
	private StartCause startCause;
	private int priority = 0;

	public QuestAwaitingQueue(UUID uuid, String modelId, UserInfo leader, List<UserInfo> coopPlayers, StartCause startCause, int priority) {
		this.uuid = uuid;
		this.modelId = modelId;
		this.leader = leader;
		this.coopPlayers = coopPlayers == null ? new ArrayList<UserInfo>() : coopPlayers;
		this.startCause = startCause;
		this.priority = priority;
	}

	// get
	public UUID getUniqueId() {
		return uuid;
	}

	public String getModel() {
		return modelId;
	}

	public UserInfo getLeader() {
		return leader;
	}

	public List<UserInfo> getCoopPlayers() {
		return coopPlayers;
	}

	public List<UserInfo> getAllPlayers() {
		return Utils.asListMultiple(leader, coopPlayers);
	}

	public StartCause getStartCause() {
		return startCause;
	}

	public int getPriority() {
		return priority;
	}

	public void setPriority(int priority) {
		this.priority = priority;
	}

	public boolean isOnline() {
		return leader.toPlayer() != null && UserInfo.getOnlinePlayers(coopPlayers).size() == coopPlayers.size();
	}
	
	public boolean hasPlayer(UserInfo user) {
		return leader.equals(user) || coopPlayers.contains(user);
	}

	// methods
	@Override
	public boolean equals(Object obj) {
		if (!Utils.instanceOf(obj, QuestAwaitingQueue.class)) {
			return false;
		}
		QuestAwaitingQueue other = (QuestAwaitingQueue) obj;
		return modelId.equals(other.modelId) && leader.equals(other.leader) && coopPlayers.equals(other.coopPlayers) && startCause.equals(other.startCause);
	}

}
