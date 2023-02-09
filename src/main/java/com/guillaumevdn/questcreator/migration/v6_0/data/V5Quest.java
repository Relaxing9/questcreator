package com.guillaumevdn.questcreator.migration.v6_0.data;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestState;

public class V5Quest {

	// ----- settings
	public UUID uuid;
	public String modelId;
	public QuestState state;
	public long started = 0L, lastUpdate = 0L, ended = 0L, pauseTime = 0L;
	public V5StartCause startCause;
	public V5StopCause stopCause;
	public QuestEndType endType;
	public Map<String, String> users;

	// ----- branches and objects
	public Map<String, V5ActiveBranch> currentBranches;
	public Map<String, Map<String, V5ActiveBranch>> currentIndividualBranches;
	public List<String> joinOrder;
	public List<String> followedPath;
	public String lastPlayerObject;
	public boolean cameraMode = false;

	// ----- items, mobs and checkpoint
	public List<String> items;
	public List<UUID> mobs;
	public V5SavedCheckpoint savedCheckpoint;

}
