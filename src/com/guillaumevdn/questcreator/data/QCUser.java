package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataElement;
import com.guillaumevdn.gcore.lib.data.mysql.Query;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.Cooldown;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.util.JournalEntry;
import com.guillaumevdn.questcreator.util.QuestHistoryElement;

public class QCUser extends DataElement {

	// static get
	public static QCUser get(Object param) {
		return QuestCreator.inst().getData().getUsers().getElement(param);
	}

	public static boolean areQuestsLoaded(Object param) {
		QCUser user =  get(param);
		return user != null && user.loadedQuests();
	}

	// loaded quests
	private transient boolean loadedQuests = false;

	public boolean loadedQuests() {
		return loadedQuests;
	}

	public void setLoadedQuests(boolean loadedQuests) {
		this.loadedQuests = loadedQuests;
	}

	// base
	private UserInfo user;
	private List<QuestHistoryElement> questHistory = new ArrayList<QuestHistoryElement>();
	private Map<String, Long> questCooldownEnd = new HashMap<String, Long>();
	private Map<String, String> variables = new HashMap<String, String>();
	private List<JournalEntry> journal = new ArrayList<JournalEntry>();
	private Boolean journalToggle = false, scoreboardToggle = true, actionbarToggle = true, bossbarToggle = true;
	private Map<String, PoolData> poolData = new HashMap<String, PoolData>();

	QCUser(UserInfo user) {
		this.user = user;
	}

	// get
	public UserInfo getInfo() {
		return user;
	}

	/**
	 * @return the completed quest history
	 */
	public List<QuestHistoryElement> getQuestHistory() {
		return Collections.unmodifiableList(questHistory);
	}

	/**
	 * @param modelId the quest model id
	 * @return the completed quest history for the specified model
	 */
	public LinkedList<QuestHistoryElement> getQuestHistory(String modelId) {
		LinkedList<QuestHistoryElement> history = new LinkedList<QuestHistoryElement>();
		for (QuestHistoryElement quest : questHistory) {
			if (quest.getModel().equalsIgnoreCase(modelId)) {
				history.add(quest);
			}
		}
		return history;
	}

	/**
	 * @return the completed quest history (models ids only)
	 */
	public LinkedList<String> getQuestHistoryModelsIds() {
		LinkedList<String> models = new LinkedList<String>();
		for (QuestHistoryElement data : questHistory) {
			if (!models.contains(data.getModel())) {
				models.add(data.getModel());
			}
		}
		return models;
	}

	/**
	 * @param modelId the quest model id
	 * @return the size of the completed quest history for the specified model
	 */
	public int getQuestHistorySize(String modelId) {
		int count = 0;
		for (QuestHistoryElement quest : Utils.asList(questHistory)) {
			if (quest.getModel() == null) {
				questHistory.remove(quest);
			} else if (quest.getModel().equalsIgnoreCase(modelId)) {
				count++;
			}
		}
		return count;
	}

	/**
	 * @param group the group
	 * @return the size of the completed quest history for the specified group - might return an incorrect result if some parseable values contain placeholders and the user is offline
	 */
	public int getQuestHistorySize(Group group) {
		int count = 0;
		List<String> groupModels = group.getQuests(user.toPlayer());
		for (QuestHistoryElement quest : questHistory) {
			if (groupModels.contains(quest.getModel())) {
				count++;
			}
		}
		return count;
	}

	/**
	 * @param modelId the quest model id
	 * @return the last completed quest history element for the specified model (or null if none found)
	 */
	public QuestHistoryElement getLastQuestHistory(String modelId) {
		List<QuestHistoryElement> reverse = Utils.asReverseList(questHistory);
		for (QuestHistoryElement history : reverse) {
			if (history.getModel().equalsIgnoreCase(modelId)) {
				return history;
			}
		}
		return null;
	}

	/**
	 * Add an element to the quest history
	 * @param element the quest history element to add
	 */
	public void addQuestHistory(QuestHistoryElement element, boolean push) {
		if (element == null || element.getFollowedPath() == null || element.getModel() == null || element.getStartCause() == null || element.getStopCause() == null || element.getUniqueId() == null) return;
		questHistory.add(element);
		if (push) pushAsync();
	}

	/**
	 * Remove a model from the quest history
	 * @param modelId the quest model id
	 * @param push true if we should push the data
	 * @return the removal count
	 */
	public int removeQuestHistory(String modelId, boolean push) {
		return removeQuestHistory(modelId, Integer.MAX_VALUE, false, push);
	}

	/**
	 * Remove a model from the quest history
	 * @param modelId the quest model id
	 * @param limit the maximum amount of times it can be removed
	 * @param reverseOrder true if we should start by the end
	 * @param push true if we should push the data
	 * @return the removal count
	 */
	public int removeQuestHistory(String modelId, int limit, boolean reverseOrder, boolean push) {
		int count = 0;
		boolean save = false;
		for (QuestHistoryElement data : (reverseOrder ? Utils.asReverseList(questHistory) : Utils.asList(questHistory))) {
			if (data.getModel().equalsIgnoreCase(modelId)) {
				questHistory.remove(data);
				save = true;
				if (++count >= limit) {
					break;
				}
			}
		}
		if (questCooldownEnd.containsKey(modelId)) {
			questCooldownEnd.remove(modelId);
			save = true;
		}
		if (save && push) {
			pushAsync();
		}
		return count;
	}

	/**
	 * Clear the quest history and reset cooldowns
	 */
	public void clearQuestHistory() {
		questHistory.clear();
		questCooldownEnd.clear();
		pushAsync();
	}

	/**
	 * @param modelId the quest model id
	 * @return true if the cooldown is over for the specified model - might return an incorrect result if some parseable values contain placeholders and the user is offline
	 */
	public boolean isCooldownOver(String modelId) {
		Model model = QuestCreator.inst().getModuleManager().getModel(modelId);
		Cooldown cooldown = model.getCooldown(getInfo().toPlayer());
		if (cooldown != null && questCooldownEnd.containsKey(modelId) && (model != null && cooldown.getType().equals(Cooldown.Type.DISABLED) ? true : questCooldownEnd.get(modelId) < System.currentTimeMillis())) {
			questCooldownEnd.remove(modelId);
			pushAsync();
		}
		return !questCooldownEnd.containsKey(modelId);
	}

	/**
	 * Set the cooldown end for the specified model
	 * @param modelId the quest model id
	 * @end the end time (epoch)
	 */
	public void setCooldownEnd(String modelId, long end, boolean push) {
		questCooldownEnd.put(modelId, end);
		if (push) pushAsync();
	}

	/**
	 * @param modelId the quest model id
	 * @return the remaining cooldown for the specified model, or 0L if no cooldown
	 */
	public long getRemainingCooldown(String modelId) {
		return isCooldownOver(modelId) ? 0L : questCooldownEnd.get(modelId) - System.currentTimeMillis();
	}

	/**
	 * @return the variables names
	 */
	public Set<String> getVariables() {
		return Collections.unmodifiableSet(variables.keySet());
	}

	/**
	 * @param variable the variable name
	 * @return true if the user has a specific value for that variable
	 */
	public boolean hasVariable(String variable) {
		return variables.containsKey(variable);
	}

	/**
	 * @param variable the variable name
	 * @return the value assigned to the variable, or a string containing <code>0</code> if none found
	 */
	public String getVariable(String variable) {
		String value = variables.containsKey(variable) ? variables.get(variable) : "0";
		return value;
	}

	/**
	 * Assign a value to a variable
	 * @param variable the variable name
	 * @param value the value to assign
	 */
	public void setVariable(String variable, String value) {
		if (value == null) {
			deleteVariable(variable);
		} else if (!variables.containsKey(variable) || !variables.get(variable).equals(value)) {
			variables.put(variable, value);
			pushAsync();
		}
	}

	/**
	 * Delete a variable from the user variable list. The value returned will be 0 (default) when using {@link #getVariable(String)}
	 * @param variable the variable name
	 */
	public void deleteVariable(String variable) {
		if (variables.containsKey(variable)) {
			variables.remove(variable);
			pushAsync();
		}
	}

	/**
	 * @return the journal entries
	 */
	public List<JournalEntry> getJournal() {
		return Collections.unmodifiableList(journal);
	}

	/**
	 * Add an entry to the quest journal
	 * @param entry the entry to add
	 */
	public void addJournalEntry(JournalEntry entry) {
		journal.add(entry);
		pushAsync();
	}

	/**
	 * Remove entries from the quest journal with the specified id
	 * @param id the entries id
	 * @return the removed entries
	 */
	public List<JournalEntry> removeJournalEntries(String id) {
		List<JournalEntry> removed = new ArrayList<JournalEntry>();
		for (JournalEntry entry : Utils.asList(journal)) {
			if (entry.getId().equals(id)) {
				journal.remove(entry);
				removed.add(entry);
			}
		}
		if (!removed.isEmpty()) {
			pushAsync();
		}
		return removed;
	}

	/**
	 * Remove all entries from the quest journal
	 * @return the removed entries
	 */
	public List<JournalEntry> clearJournal() {
		List<JournalEntry> removed = Utils.asList(journal);
		journal.clear();
		if (!removed.isEmpty()) {
			pushAsync();
		}
		return removed;
	}

	/**
	 * @return true if the quest journal is toggled on
	 */
	public boolean isJournalToggle() {
		return journalToggle;
	}

	/**
	 * Toggle quest journal
	 * @param toggle new toggle value
	 */
	public void setJournalToggle(boolean toggle) {
		this.journalToggle = toggle;
		pushAsync();
	}

	public boolean isScoreboardToggle() {
		return scoreboardToggle;
	}

	public void setScoreboardToggle(boolean scoreboardToggle) {
		this.scoreboardToggle = scoreboardToggle;
		pushAsync();
	}
	
	public boolean isActionbarToggle() {
		return actionbarToggle;
	}
	
	public void setActionbarToggle(boolean actionbarToggle) {
		this.actionbarToggle = actionbarToggle;
		pushAsync();
	}
	
	public boolean isBossbarToggle() {
		return bossbarToggle;
	}
	
	public void setBossbarToggle(boolean bossbarToggle) {
		this.bossbarToggle = bossbarToggle;
		pushAsync();
	}

	public Map<String, PoolData> getPoolData() {
		return Collections.unmodifiableMap(poolData);
	}

	public PoolData getPoolData(String poolId) {
		return poolData.get(poolId.toLowerCase());
	}

	public void updatePoolData(String poolId, PoolData pool) {
		if (pool == null) {
			if (poolData.containsKey(poolId.toLowerCase())) {
				poolData.remove(poolId.toLowerCase());
				pushAsync();
			}
		} else {
			poolData.put(poolId.toLowerCase(), pool);
			pushAsync();
		}
	}

	/**
	 * Remove a pool from the pool data
	 * @param poolId the quest pool id
	 * @param push true if we should push the data
	 */
	public void removePoolData(String poolId, boolean push) {
		if (poolData.remove(poolId) != null && push) {
			pushAsync();
		}
	}

	public void clearPoolData() {
		poolData.clear();
		pushAsync();
	}

	@Override
	public void deleteAsync() {
		super.deleteAsync();
	}

	// data
	@Override
	protected final UserBoard getBoard() {
		return QuestCreator.inst().getData().getUsers();
	}

	@Override
	protected final String getDataId() {
		return user.toString();
	}

	private static final class JsonData {
		private final List<QuestHistoryElement> questHistory;
		private final Map<String, Long> questCooldownEnd;
		private final Map<String, String> variables;
		private final List<JournalEntry> journal;
		private final Boolean journalToggle, scoreboardToggle, actionbarToggle, bossbarToggle;
		private final Map<String, PoolData> poolData;
		private JsonData(QCUser user) {
			this.questHistory = user.questHistory;
			this.questCooldownEnd = user.questCooldownEnd;
			this.variables = user.variables;
			this.journal = user.journal;
			this.journalToggle = user.journalToggle;
			this.scoreboardToggle = user.scoreboardToggle;
			this.actionbarToggle = user.actionbarToggle;
			this.bossbarToggle = user.bossbarToggle;
			this.poolData = user.poolData;
		}
	}

	private void readJsonData(JsonData data) {
		// reset cache
		this.questHistory.clear();
		this.questCooldownEnd.clear();
		this.variables.clear();
		this.journal.clear();
		this.journalToggle = false;
		this.poolData.clear();
		// replace
		this.questHistory.addAll(data.questHistory);
		this.questCooldownEnd.putAll(data.questCooldownEnd);
		this.variables.putAll(data.variables);
		this.journal.addAll(data.journal);
		this.journalToggle = data.journalToggle;
		if (data.scoreboardToggle != null) this.scoreboardToggle = data.scoreboardToggle;
		if (data.actionbarToggle != null) this.actionbarToggle = data.actionbarToggle;
		if (data.bossbarToggle != null) this.bossbarToggle = data.bossbarToggle;
		if (data.poolData != null) this.poolData.putAll(data.poolData);
	}

	@Override
	protected final void jsonPull() {
		File file = getBoard().getJsonFile(this);
		JsonData data = Utils.loadFromGson(JsonData.class, file, true, QuestCreator.GSON);
		if (data != null) {
			readJsonData(data);
		}
	}

	@Override
	protected final void jsonPush() {
		File file = getBoard().getJsonFile(this);
		Utils.saveToGson(new JsonData(this), file, QuestCreator.GSON);
	}

	@Override
	protected final void jsonDelete() {
		File file = getBoard().getJsonFile(this);
		if (file.exists()) {
			file.delete();
		}
	}

	// MySQL
	@Override
	protected final void mysqlPull(ResultSet set) throws SQLException {
		// data
		JsonData data = QuestCreator.UNPRETTY_GSON.fromJson(set.getString("data"), JsonData.class);
		if (data != null) {
			readJsonData(data);
		}
	}

	@Override
	protected final Query getMySQLPullQuery() {
		return new Query("SELECT * FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

	@Override
	protected final Query getMySQLPushQuery() {
		return new Query("REPLACE INTO `" + getBoard().getMySQLTable() + "`(`id`,`data`) VALUES(?,?);", getDataId(), QuestCreator.UNPRETTY_GSON.toJson(new JsonData(this)));
	}

	@Override
	protected final Query getMySQLDeleteQuery() {
		return new Query("DELETE FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

}
