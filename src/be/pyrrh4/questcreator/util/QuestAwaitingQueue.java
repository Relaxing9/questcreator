package be.pyrrh4.questcreator.util;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.module.StartCause;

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

	public List<String> getAllPlayers() {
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
		return leader.getPlayer() != null && UserInfo.getOnlinePlayers(coopPlayers).size() == coopPlayers.size();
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
