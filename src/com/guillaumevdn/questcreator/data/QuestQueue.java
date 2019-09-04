package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataSingleton;
import com.guillaumevdn.gcore.lib.data.mysql.Query;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.quest.QuestManager.StartOrAwaitResult;
import com.guillaumevdn.questcreator.util.QuestAwaitingQueue;

public class QuestQueue extends DataSingleton {

	// fields
	private Map<String, List<QuestAwaitingQueue>> queue = new HashMap<String, List<QuestAwaitingQueue>>();

	// methods
	public Map<String, List<QuestAwaitingQueue>> getAll() {
		Map<String, List<QuestAwaitingQueue>> copy = new HashMap<String, List<QuestAwaitingQueue>>();
		for (String model : queue.keySet()) {
			copy.put(model, Collections.unmodifiableList(queue.get(model)));
		}
		return Collections.unmodifiableMap(copy);
	}

	public List<QuestAwaitingQueue> getAll(UserInfo user) {
		List<QuestAwaitingQueue> result = new ArrayList<>();
		queue.values().forEach(modelQueue -> {
			modelQueue.forEach(queue -> {
				if (queue.hasPlayer(user)) {
					result.add(queue);
				}
			});
		});
		return result;
	}

	public List<QuestAwaitingQueue> get(String model) {
		return queue.containsKey(model) ? Collections.unmodifiableList(queue.get(model)) : new ArrayList<QuestAwaitingQueue>();
	}

	public QuestAwaitingQueue get(String modelId, UserInfo leader, List<UserInfo> coopUsers) {
		List<QuestAwaitingQueue> queue = this.queue.get(modelId);
		if (queue != null) {
			for (QuestAwaitingQueue awaiting : queue) {
				if (awaiting.getLeader().equals(leader) && awaiting.getCoopPlayers().equals(coopUsers)) {
					return awaiting;
				}
			}
		}
		return null;
	}

	public void addQueue(QuestAwaitingQueue awaiting) {
		if (queue.containsKey(awaiting.getModel())) {
			queue.get(awaiting.getModel()).add(awaiting);
		} else {
			queue.put(awaiting.getModel(), Utils.asList(awaiting));
		}
		pushAsync(awaiting);
	}

	public void removeQueue(QuestAwaitingQueue awaiting) {
		if (queue.containsKey(awaiting.getModel()) && queue.get(awaiting.getModel()).contains(awaiting)) {
			removePlayersFromQueues(awaiting.getModel(), awaiting.getAllPlayers());
		}
	}

	public void removePlayersFromQueues(String modelId, Collection<UserInfo> users) {
		// check queue for this quest
		List<QuestAwaitingQueue> queue = this.queue.get(modelId);
		if (queue != null) {
			List<QuestAwaitingQueue> toPush = new ArrayList<>(), toDelete = new ArrayList<>();
			queues:for (QuestAwaitingQueue awaiting : queue) {
				// check players
				for (UserInfo user : users) {
					if (user.equals(awaiting.getLeader())) {
						toDelete.add(awaiting);
						continue queues;
					} else if (awaiting.getCoopPlayers().remove(user)) {
						toPush.add(awaiting);
						continue queues;
					}
				}
			}
			// push and delete
			if (!toDelete.isEmpty()) {
				queue.removeAll(toDelete);
				deleteAsync(toDelete);
				// notify others
				Model model = QuestCreator.inst().getModuleManager().getModel(modelId);
				for (int priority = 1; priority <= queue.size(); priority++) {
					QuestAwaitingQueue awaiting = queue.get(priority - 1);
					awaiting.setPriority(priority);
					QCLocale.MSG_QUESTCREATOR_QUESTQUEUEPLACE.send(awaiting.getAllPlayers(), "{quest}", model == null ? modelId : model.getName(awaiting.getLeader().toPlayer()), "{queue_place}", priority, "{queue_size}", queue.size());
				}
			}
			if (!toPush.isEmpty()) {
				pushAsync(toPush);
			}
		}
	}

	/**
	 * Attempt to start quests in queue
	 */
	public void startQuestQueues() {
		for (String modelId : Utils.asList(queue.keySet())) {
			startQuestQueue(modelId);
		}
	}

	public void startQuestQueue(String modelId) {
		// unknown model
		Model model = QuestCreator.inst().getModuleManager().getModel(modelId);
		if (model == null) {
			queue.remove(modelId);
			QuestCreator.inst().debug("Removing queue with unknown model id '" + modelId + "'");
			deleteAsync(modelId);
			return;
		}
		// try to start current queue
		List<QuestAwaitingQueue> queue = this.queue.get(modelId);
		if (queue == null) return;
		List<QuestAwaitingQueue> toDelete = new ArrayList<QuestAwaitingQueue>();
		final int initialSize = queue.size();
		for (QuestAwaitingQueue awaiting : Utils.asList(queue)) {
			if (awaiting.isOnline()) {
				StartOrAwaitResult result = QuestCreator.inst().getQuestManager().startOrAwait(model, awaiting.getStartCause(), awaiting.getLeader().toPlayer(), UserInfo.getOnlinePlayers(awaiting.getCoopPlayers()), false, true, false, false, true, true, true, true, true, true, true, true, true, true, true, true, true);
				if (result.equals(StartOrAwaitResult.STARTED) || result.equals(StartOrAwaitResult.AWAITING_PLAYERS)) {
					queue.remove(awaiting);
					toDelete.add(awaiting);
				}
			}
		}
		// notify place change
		if (queue.size() != initialSize) {
			for (int priority = 1; priority <= queue.size(); priority++) {
				QuestAwaitingQueue awaiting = queue.get(priority - 1);
				awaiting.setPriority(priority);
				QCLocale.MSG_QUESTCREATOR_QUESTQUEUEPLACE.send(awaiting.getAllPlayers(), "{quest}", model.getName(awaiting.getLeader().toPlayer()), "{queue_place}", priority, "{queue_size}", queue.size());
			}
			pushAsync(queue);
			if (!toDelete.isEmpty()) deleteAsync(toDelete);
		}
	}

	// data
	private static final class JsonData {
		private final Map<String, List<QuestAwaitingQueue>> queue;
		protected JsonData(QuestQueue board) {
			this.queue = board.queue;
		}
	}

	@Override
	public QCDataManager getDataManager() {
		return QuestCreator.inst().getData();
	}

	@Override
	protected final File getJsonFile() {
		return new File(GCore.inst().getDataRootFolder() + "/questcreator_queues.json");
	}

	@Override
	protected final void jsonPull() {
		File file = getJsonFile();
		if (file.exists()) {
			JsonData data = Utils.loadFromGson(JsonData.class, file, true, QuestCreator.GSON);
			this.queue.putAll(data.queue);
		}
	}

	@Override
	protected final void jsonPush() {
		Utils.saveToGson(new JsonData(this), getJsonFile(), QuestCreator.GSON);
	}

	@Override
	protected final void jsonDelete() {
		File file = getJsonFile();
		if (file.exists()) {
			file.delete();
		}
	}

	@Override
	protected final String getMySQLTable() {
		return "questcreator_queues";
	}

	@Override
	protected final Query getMySQLInitQuery() {
		return new Query("CREATE TABLE IF NOT EXISTS `" + getMySQLTable() + "`(" +
				"id CHAR(36) NOT NULL," +
				"model_id VARCHAR(50) NOT NULL," +
				"leader_id VARCHAR(100) NOT NULL," +
				"players_ids TEXT NOT NULL," +
				"start_cause VARCHAR(50) NOT NULL," +
				"priority SMALLINT NOT NULL," +
				"PRIMARY KEY(id)" +
				") ENGINE=InnoDB DEFAULT CHARSET=?;", "utf8");
	}

	@Override
	protected final void mysqlPull() throws SQLException {
		ResultSet set = getDataManager().performMySQLGetQuery(new Query("SELECT * FROM `" + getMySQLTable() + "`;"));
		if (set != null) {
			while (set.next()) {
				// decode
				UUID id = UUID.fromString(set.getString("id"));
				String modelId = set.getString("model_id");
				String[] leaderRaw = set.getString("leader_id").split("_");
				UserInfo leader = new UserInfo(UUID.fromString(leaderRaw[0]), leaderRaw[1]);
				List<UserInfo> coopPlayers = new ArrayList<UserInfo>();
				for (String raw : Utils.split(",", set.getString("players_ids"), false)) {
					String split[] = raw.split("_");
					coopPlayers.add(new UserInfo(UUID.fromString(split[0]), split[1]));
				}
				StartCause startCause = Utils.valueOfOrNull(StartCause.class, set.getString("start_cause"));
				int priority = set.getInt("priority");
				// register
				if (queue.containsKey(modelId)) {
					queue.get(modelId).add(new QuestAwaitingQueue(id, modelId, leader, coopPlayers, startCause, priority));
				}
			}
		}
	}

	@Override
	protected final void mysqlPush(Object... params) {
		if (params == null || params.length == 0) {
			throw new IllegalArgumentException();
		}
		if (params[0] instanceof QuestAwaitingQueue) {
			getDataManager().performMySQLUpdateQuery(getMySqlPushQuery((QuestAwaitingQueue) params[0]));
		} else if (params[0] instanceof Collection<?>) {
			Query query = new Query();
			for (QuestAwaitingQueue awaiting : (Collection<QuestAwaitingQueue>) params[0]) {
				query.add(getMySqlPushQuery(awaiting));
			}
			getDataManager().performMySQLUpdateQuery(query);
		}
	}

	private final Query getMySqlPushQuery(QuestAwaitingQueue awaiting) {
		return new Query("REPLACE INTO `" + getMySQLTable() + "`(`id`,`model_id`,`leader_id`,`players_ids`,`start_cause`,`priority`)"
				+ "VALUES(?,?,?,?,?," + awaiting.getPriority() + ";", awaiting.getUniqueId().toString(), awaiting.getModel(), awaiting.getLeader().toString(),
				Utils.asNiceString(awaiting.getCoopPlayers(), false), awaiting.getStartCause().toString());
	}

	@Override
	protected final void mysqlDelete(Object... params) {
		if (params != null && params.length > 0) {
			if (params[0] instanceof String) {
				String modelId = (String) params[0];
				getDataManager().performMySQLUpdateQuery(new Query("DELETE FROM `" + getMySQLTable() + "` WHERE `model_id`=M;", modelId));
			} else if (params[0] instanceof QuestAwaitingQueue) {
				QuestAwaitingQueue awaiting = (QuestAwaitingQueue) params[0];
				getDataManager().performMySQLUpdateQuery(new Query("DELETE FROM `" + getMySQLTable() + "` WHERE `id`=?;", awaiting.getUniqueId().toString()));
			} else if (params[0] instanceof Collection<?>) {
				List<String> ids = new ArrayList<String>();
				for (QuestAwaitingQueue awaiting : (Collection<QuestAwaitingQueue>) params[0]) {
					ids.add(awaiting.getUniqueId().toString());
				}
				getDataManager().performMySQLUpdateQuery(new Query("DELETE FROM `" + getMySQLTable() + "` WHERE `id` IN (?)", Utils.asNiceString(ids, false)));
			}
		} else {
			getDataManager().performMySQLUpdateQuery(new Query("DELETE FROM `" + getMySQLTable() + "`;"));
		}
	}

}
