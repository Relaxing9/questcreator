package com.guillaumevdn.questcreator.util;

import java.util.List;
import java.util.UUID;

import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.StopCause;

public class QuestHistoryElement {

	// base
	private UUID uuid;
	private String modelId;
	private List<FollowedObjectData> followedPath;
	private long started, lastUpdate, ended, pauseTime;
	private StartCause startCause;
	private StopCause stopCause;

	public QuestHistoryElement(UUID uuid, String modelId, List<FollowedObjectData> followedPath, long started, long lastUpdate, long ended, long pauseTime, StartCause startCause, StopCause stopCause) {
		this.uuid = uuid;
		this.modelId = modelId;
		this.followedPath = followedPath;
		this.started = started;
		this.lastUpdate = lastUpdate;
		this.ended = ended;
		this.pauseTime = pauseTime;
		this.startCause = startCause;
		this.stopCause = stopCause;
	}

	// get
	public UUID getUniqueId() {
		return uuid;
	}

	public String getModel() {
		return modelId;
	}

	public List<FollowedObjectData> getFollowedPath() {
		return followedPath;
	}

	public boolean containsFollowedPath(String branchId, String objectId, String additionalValue) {
		for (FollowedObjectData data : followedPath) {
			if (data.getBranchId().equalsIgnoreCase(branchId) && data.getObjectId().equalsIgnoreCase(objectId) && (additionalValue == null ? true : additionalValue.equals(data.getAdditionalValue()))) {
				return true;
			}
		}
		return false;
	}

	public long getStarted() {
		return started;
	}

	public long getLastUpdate() {
		return lastUpdate;
	}

	public long getEnded() {
		return ended;
	}

	public long getPauseTime() {
		return pauseTime;
	}

	public StartCause getStartCause() {
		return startCause;
	}

	public StopCause getStopCause() {
		return stopCause;
	}

}
