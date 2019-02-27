package be.pyrrh4.questcreator.util;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.model.util.StartCause;

public class QuestAwaitingQueue {

	// base
	private UUID uuid;
	private String modelId;
	private PCUser leader;
	private List<PCUser> coopPlayers;
	private StartCause startCause;
	private int priority = 0;

	public QuestAwaitingQueue(UUID uuid, String modelId, PCUser leader, List<PCUser> coopPlayers, StartCause startCause, int priority) {
		this.uuid = uuid;
		this.modelId = modelId;
		this.leader = leader;
		this.coopPlayers = coopPlayers == null ? new ArrayList<PCUser>() : coopPlayers;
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

	public PCUser getLeader() {
		return leader;
	}

	public List<PCUser> getCoopPlayers() {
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
		return leader.getPlayer() != null && PCUser.getOnlinePlayers(coopPlayers).size() == coopPlayers.size();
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
