package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataBoard;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;
import com.guillaumevdn.gcore.lib.data.mysql.Query;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class QuestBoard extends DataBoard<Quest> {

	// fields
	private Map<UUID, Quest> activeQuests = new HashMap<UUID, Quest>();
	private BukkitTask saveTask = null;

	// methods
	/**
	 * @return the active quests (map key is the quest UUID). Some might be paused because all players aren't online.
	 */
	public Map<UUID, Quest> getAll() {
		return Collections.unmodifiableMap(activeQuests);
	}

	/**
	 * Remove a list of quests from the cache
	 * @param quests the quests to remove
	 */
	public void unload(List<Quest> quests) {
		for (UUID uuid : activeQuests.keySet()) {
			if (quests.contains(activeQuests.get(uuid))) {
				activeQuests.remove(uuid);
			}
		}
	}

	/**
	 * Register and save a quest
	 */
	public void add(Quest quest) {
		if (!activeQuests.containsKey(quest.getUniqueId())) {
			activeQuests.put(quest.getUniqueId(), quest);
			quest.pushAsync();
		}
	}

	/**
	 * Delete and unregister an active quest
	 */
	public void delete(UUID quest) {
		if (activeQuests.containsKey(quest)) {
			activeQuests.remove(quest).deleteAsync();
		}
	}

	/**
	 * Clean a list of quests from the board cache
	 */
	public void clean(List<Quest> quests) {
		for (Quest quest : quests) {
			clean(quest);
		}
	}

	/**
	 * Clean a quest from the board cache
	 */
	public void clean(Quest quest) {
		activeQuests.remove(quest.getUniqueId());
	}

	/**
	 * Get an active quest by its UUID
	 * @param param the quest UUID
	 */
	@Override
	public Quest getElement(Object param) {
		if (param instanceof UUID) {
			return activeQuests.get((UUID) param);
		}
		throw new IllegalArgumentException("param type " + param.getClass() + " must be an UUID");
	}

	/**
	 * @return a list containing the active quests for the specified user
	 */
	public List<Quest> getElements(UserInfo user) {
		List<Quest> quests = new ArrayList<Quest>();
		for (Quest quest : activeQuests.values()) {
			if (quest.isUser(user)) {
				quests.add(quest);
			}
		}
		return quests;
	}

	/**
	 * @return a list containing the active quests for the specified user where he's the leader
	 */
	public List<Quest> getElementsLeader(UserInfo user) {
		List<Quest> quests = new ArrayList<Quest>();
		for (Quest quest : activeQuests.values()) {
			if (quest.getLeader().equals(user)) {
				quests.add(quest);
			}
		}
		return quests;
	}

	/**
	 * @return a list containing the active quests for the specified user and group
	 */
	public List<Quest> getElements(UserInfo user, Group group) {
		List<Quest> quests = new ArrayList<Quest>();
		List<String> groupQuests = group.getQuests(user.toPlayer());
		for (Quest quest : activeQuests.values()) {
			if (groupQuests.contains(quest.getModel().getId()) && quest.isUser(user)) {
				quests.add(quest);
			}
		}
		return quests;
	}

	/**
	 * @param modelId the model id
	 * @return a list containing the active quests with the specified model id
	 */
	public List<Quest> getElements(String modelId) {
		List<Quest> quests = new ArrayList<Quest>();
		for (Quest quest : activeQuests.values()) {
			if (quest.getModel().getId().equalsIgnoreCase(modelId)) {
				quests.add(quest);
			}
		}
		return quests;
	}

	/**
	 * @param user the user
	 * @param modelId the model id
	 * @return a list containing the active quests with the specified model id for the specified user
	 */
	public Quest getElement(UserInfo user, String modelId) {
		for (Quest quest : activeQuests.values()) {
			if (quest.isUser(user) && quest.getModel().getId().equalsIgnoreCase(modelId)) {
				return quest;
			}
		}
		return null;
	}

	/**
	 * @return a list containing the models ids of the active quests for the specified user
	 */
	public List<String> getModels(UserInfo user) {
		List<String> ids = new ArrayList<String>();
		for (Quest quest : activeQuests.values()) {
			if (quest.isUser(user) && !ids.contains(quest.getModel().getId())) {
				ids.add(quest.getModel().getId());
			}
		}
		return ids;
	}

	/**
	 * @param modelId the model id
	 * @return true if the user has an active quest with the specified model id
	 */
	public boolean has(UserInfo user, String modelId) {
		for (Quest quest : activeQuests.values()) {
			if (quest.isUser(user) && quest.getModel().getId().equalsIgnoreCase(modelId)) {
				return true;
			}
		}
		return false;
	}

	public void cleanDuplicates() {
		// get leaders of quests
		LinkedHashSet<UserInfo> users = new LinkedHashSet<UserInfo>();
		for (Quest quest : activeQuests.values()) {
			users.add(quest.getLeader());
		}
		// check all leaders
		Set<Quest> toRemove = new HashSet<Quest>();
		for (UserInfo user : users) {
			Set<String> models = new HashSet<String>();
			for (Quest quest : getElements(user)) {
				if (!models.add(quest.getModelId())) {
					toRemove.add(quest);
				}
			}
		}
		// remove quests
		if (!toRemove.isEmpty()) {
			for (Quest quest : toRemove) {
				activeQuests.remove(quest.getUniqueId());
				QuestCreator.inst().pluginLog(quest, null, null, null, null, "This quest is considered duplicated for leader and was stopped");
			}
			deleteAsync(toRemove);
		}
	}

	// data
	public void enable() {
		this.saveTask = new BukkitRunnable() {
			@Override
			public void run() {
				List<Quest> push = new ArrayList<Quest>();
				for (Quest quest : activeQuests.values()) {
					if (!quest.isPaused()) {
						push.add(quest);
					}
				}
				pushAsync(push);
			}
		}.runTaskTimer(getDataManager().getPlugin(), 1200L, 1200L);
	}

	public void disable() {
		if (saveTask != null) {
			saveTask.cancel();
		}
	}

	@Override
	public QCDataManager getDataManager() {
		return QuestCreator.inst().getData();
	}

	private Set<UserInfo> worthwhileQuestsUsers = new HashSet<UserInfo>();
	public void pullAsync(List<UserInfo> forUsers, final Callback callback) {
		worthwhileQuestsUsers.addAll(forUsers);
		QuestCreator.inst().pluginLog(null, null, null, null, null, "{QUEST-LOAD} Pulling quest board for users " + Utils.asNiceString(UserInfo.getPlayerNames(forUsers), true));
		pullAsync(callback);
	}

	@Override
	public final File getJsonFile(Quest element) {
		return new File(GCore.inst().getDataRootFolder() + "/questcreator_quests_v5/" + element.getUniqueId().toString() + ".json");
	}

	@Override
	protected final void jsonPull() {
		if (worthwhileQuestsUsers.isEmpty()) {
			throw new UnsupportedOperationException("can't pull the whole quest board");
		}
		File root = new File(GCore.inst().getDataRootFolder() + "/questcreator_quests_v5/");
		if (root.exists() && root.isDirectory()) {
			List<String> cleanModels = new ArrayList<String>();
			List<Quest> toDelete = new ArrayList<Quest>();
			// iterate through files
			for (File questFile : root.listFiles()) {
				if (questFile.getName().endsWith(".json")) {
					// decode quest UUID
					UUID uuid;
					try {
						uuid = UUID.fromString(questFile.getName().substring(0, questFile.getName().length() - 5));
					} catch (Throwable ignored) {
						continue;
					}
					// pull quest
					Quest quest = new Quest(uuid);
					quest.jsonPull();
					// remove if model is invalid
					if (QuestCreator.inst().getModuleManager().getModel(quest.getModelId()) == null) {
						toDelete.add(quest);
						if (!cleanModels.contains(quest.getModelId())) cleanModels.add(quest.getModelId());
					}
					// set as active
					else if (quest.isAtLeastOneUser(worthwhileQuestsUsers)) {
						activeQuests.put(uuid, quest);
						QuestCreator.inst().pluginLog(null, null, null, null, null, "{QUEST-LOAD} Pulled quest " + quest.getUniqueId().toString() + ", users : " + Utils.asNiceString(UserInfo.getPlayerNames(quest.getUsers()), true));
					}
				}
			}
			// delete and log
			if (!toDelete.isEmpty()) {
				deleteAsync(toDelete);
				QuestCreator.inst().warning("Cleaned " + toDelete.size() + " quest" + Utils.getPlural(toDelete.size()) + " with invalid model" + Utils.getPlural(cleanModels.size()) + " : " + Utils.asNiceString(cleanModels, true));
			}
		}
		worthwhileQuestsUsers.clear();
	}

	@Override
	protected final void jsonDelete() {
		File root = new File(GCore.inst().getDataRootFolder() + "/questcreator_quests_v5/");
		if (root.exists() && root.isDirectory()) {
			root.delete();
		}
	}

	// MySQL
	@Override
	public final String getMySQLTable() {
		return "questcreator_quests_v5";
	}

	@Override
	protected final Query getMySQLInitQuery() {
		return new Query("CREATE TABLE IF NOT EXISTS `" + getMySQLTable() + "`("
				+ "`id` CHAR(36) NOT NULL,"
				+ "`data` LONGTEXT NOT NULL,"
				+ "PRIMARY KEY(`id`)"
				+ ") ENGINE=`InnoDB` DEFAULT CHARSET=?;", "utf8");
	}

	@Override
	protected final void mysqlPull() throws SQLException {
		if (worthwhileQuestsUsers.isEmpty()) {
			throw new UnsupportedOperationException("can't pull the whole quest board");
		}
		List<String> cleanModels = new ArrayList<String>();
		List<Quest> toDelete = new ArrayList<Quest>();
		// iterate through rows
		ResultSet set = getDataManager().performMySQLGetQuery(new Query("SELECT * FROM `" + getMySQLTable() + "`;"));
		while (set.next()) {
			// decode quest
			UUID uuid = UUID.fromString(set.getString("id"));
			Quest quest = new Quest(uuid);
			quest.mysqlPull(set);
			// remove if model is invalid
			if (QuestCreator.inst().getModuleManager().getModel(quest.getModelId()) == null) {
				toDelete.add(quest);
				if (!cleanModels.contains(quest.getModelId())) cleanModels.add(quest.getModelId());
			}
			// set as active
			else if (quest.isAtLeastOneUser(worthwhileQuestsUsers)) {
				activeQuests.put(uuid, quest);
			}
		}
		worthwhileQuestsUsers.clear();
		// delete and log
		if (!toDelete.isEmpty()) {
			deleteAsync(toDelete);
			QuestCreator.inst().warning("Cleaned " + toDelete.size() + " quest" + Utils.getPlural(toDelete.size()) + " with invalid model" + Utils.getPlural(cleanModels.size()) + " : " + Utils.asNiceString(cleanModels, true));
		}
	}

	@Override
	protected final void mysqlDelete() {
		getDataManager().performMySQLUpdateQuery(new Query("DELETE FROM `" + getMySQLTable() + "`;"));
	}

}
