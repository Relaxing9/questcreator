package com.guillaumevdn.questcreator.data.user;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestPathObject;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUserRole;

/**
 * @author GuillaumeVDN
 */
public final class QuestHistoryElement {

	private final String modelId;
	private final List<UUID> players;
	private final List<QuestPathObject> followedPath;
	private final long started, ended, pauseTime;
	private final QuestStartCause startCause;
	private final QuestStopCause stopCause;
	private final QuestEndType endType;

	public QuestHistoryElement(String modelId, List<UUID> players, List<QuestPathObject> followedPath, long started, long ended, long pauseTime,
			QuestStartCause startCause, QuestStopCause stopCause, QuestEndType endType) {
		this.modelId = modelId.toLowerCase();
		this.players = Collections.unmodifiableList(players);
		this.followedPath = Collections.unmodifiableList(followedPath);
		this.started = started;
		this.ended = ended;
		this.pauseTime = pauseTime;
		this.startCause = startCause;
		this.stopCause = stopCause;
		this.endType = endType;
	}

	// ----- get
	public String getModelId() {
		return modelId;
	}

	public List<UUID> getPlayers() {
		return players;
	}

	public QuestUserRole getRole(UUID player) {
		int index = players.indexOf(player);
		return index == -1 ? null : (index == 0 ? QuestUserRole.LEADER : QuestUserRole.COOP);
	}

	public List<QuestPathObject> getFollowedPath() {
		return followedPath;
	}

	public boolean containsFollowedPath(String branchId, String objectId, String extraData) {
		for (QuestPathObject data : followedPath) {
			if (data.getBranchId().equalsIgnoreCase(branchId) && data.getObjectId().equalsIgnoreCase(objectId)
					&& (extraData == null ? true : extraData.equals(data.getExtraData()))) {
				return true;
			}
		}
		return false;
	}

	public long getStarted() {
		return started;
	}

	public long getEnded() {
		return ended;
	}

	public long getPauseTime() {
		return pauseTime;
	}

	public QuestStartCause getStartCause() {
		return startCause;
	}

	public QuestStopCause getStopCause() {
		return stopCause;
	}

	public QuestEndType getEndType() {
		return endType;
	}

}
