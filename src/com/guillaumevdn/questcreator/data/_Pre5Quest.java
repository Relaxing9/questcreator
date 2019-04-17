package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataElement;
import com.guillaumevdn.gcore.lib.data.mysql.Query;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.QuestState;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.util.FollowedObjectData;

/**
 * Represents an active quest
 */
public class _Pre5Quest extends DataElement {

	// settings
	public UUID uuid;
	public String modelId;
	public QuestState state = QuestState.RUNNING;
	public long started = -1L, lastUpdate = -1L, ended = -1L;
	public StartCause startCause = null;
	public StopCause stopCause = null;
	public Map<UserInfo, QuestUserRole> users = new HashMap<UserInfo, QuestUserRole>();

	// branches and objects
	public Map<String, _Pre5BranchProgression> currentBranches = new HashMap<String, _Pre5BranchProgression>();
	public List<FollowedObjectData> followedPath = new ArrayList<FollowedObjectData>();
	public Pair<String, String> lastPlayerObject = new Pair<String, String>(null, null);
	public boolean cameraMode = false;

	// items and mobs
	public List<String> items = new ArrayList<String>();
	public List<UUID> mobs = new ArrayList<UUID>();

	// constructor
	public _Pre5Quest(UUID uuid) {
		this.uuid = uuid;
	}

	// data
	@Override
	protected final _Pre5QuestBoard getBoard() {
		return _ArgImportPre5Quests.CURRENT_BOARD;
	}

	@Override
	protected String getDataId() {
		return uuid.toString();
	}

	private static final class JsonData {
		// settings
		private final String modelId;
		private final QuestState state;
		private final long started, lastUpdate, ended;
		private final StartCause startCause;
		private final StopCause stopCause;
		private final Map<UserInfo, QuestUserRole> users;
		// branches and objects
		private final Map<String, _Pre5BranchProgression> currentBranches;
		private final List<FollowedObjectData> followedPath;
		private final Pair<String, String> lastPlayerObject;
		@Deprecated private final Pair<String, String> lastProgressedObject = null;
		private final boolean cameraMode;
		// items and mobs
		private final List<String> items;
		private final List<UUID> mobs;
		// base
		private JsonData(_Pre5Quest quest) {
			this.modelId = quest.modelId;
			this.state = quest.state;
			this.started = quest.started;
			this.lastUpdate = quest.lastUpdate;
			this.ended = quest.ended;
			this.startCause = quest.startCause;
			this.stopCause = quest.stopCause;
			this.users = quest.users;
			this.currentBranches = quest.currentBranches;
			this.followedPath = quest.followedPath;
			this.lastPlayerObject = quest.lastPlayerObject;
			this.cameraMode = quest.cameraMode;
			this.items = quest.items;
			this.mobs = quest.mobs;
		}
	}

	protected final void jsonPull() {
		File file = getBoard().getJsonFile(this);
		if (file.exists()) {
			JsonData data = Utils.loadFromGson(JsonData.class, file, true, QuestCreator.GSON);
			if (data != null) {
				// clear cache
				this.users.clear();
				this.currentBranches.clear();
				this.followedPath.clear();
				this.items.clear();
				this.mobs.clear();
				// replace
				this.modelId = data.modelId;
				this.state = data.state;
				this.started = data.started;
				this.lastUpdate = data.lastUpdate;
				this.ended = data.ended;
				this.startCause = data.startCause;
				this.stopCause = data.stopCause;
				this.users.putAll(data.users);
				this.currentBranches.putAll(data.currentBranches);
				this.followedPath.addAll(data.followedPath);
				this.lastPlayerObject = data.lastPlayerObject != null ? data.lastPlayerObject.clone() : null;
				if (data.lastProgressedObject != null) this.lastPlayerObject = data.lastProgressedObject.clone();
				this.cameraMode = data.cameraMode;
				this.items.addAll(data.items);
				this.mobs.addAll(data.mobs);
			}
		}
	}

	protected final void jsonPush() {
		throw new UnsupportedOperationException();
	}

	protected final void jsonDelete() {
		File file = getBoard().getJsonFile(this);
		if (file.exists()) {
			file.delete();
		}
	}

	// MySQL
	protected final void mysqlPull(ResultSet set) throws SQLException {
		JsonData data = GCore.UNPRETTY_GSON.fromJson(set.getString("data"), JsonData.class);
		// clear cache
		this.users.clear();
		this.currentBranches.clear();
		this.followedPath.clear();
		this.items.clear();
		this.mobs.clear();
		// replace
		this.modelId = data.modelId;
		this.state = data.state;
		this.started = data.started;
		this.lastUpdate = data.lastUpdate;
		this.ended = data.ended;
		this.startCause = data.startCause;
		this.stopCause = data.stopCause;
		this.users.putAll(data.users);
		this.currentBranches.putAll(data.currentBranches);
		this.followedPath.addAll(data.followedPath);
		this.lastPlayerObject = data.lastPlayerObject != null ? data.lastPlayerObject.clone() : null;
		if (data.lastProgressedObject != null) this.lastPlayerObject = data.lastProgressedObject.clone();
		this.cameraMode = data.cameraMode;
		this.items.addAll(data.items);
		this.mobs.addAll(data.mobs);
	}

	protected final Query getMySQLPullQuery() {
		return new Query("SELECT * FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?", getDataId());
	}

	protected final Query getMySQLPushQuery() {
		throw new UnsupportedOperationException();
	}

	protected final Query getMySQLDeleteQuery() {
		return new Query("DELETE FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

}
