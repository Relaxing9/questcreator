package be.pyrrh4.questcreator.data;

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

import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.data.UserNpcData;
import be.pyrrh4.pyrcore.lib.data.DataElement;
import be.pyrrh4.pyrcore.lib.data.mysql.Query;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.Cooldown;
import be.pyrrh4.questcreator.module.group.Group;
import be.pyrrh4.questcreator.module.model.Model;
import be.pyrrh4.questcreator.util.JournalEntry;
import be.pyrrh4.questcreator.util.QuestHistoryElement;

public class QCUser extends DataElement {

	// get
	public static QCUser get(Object param) {
		return QuestCreator.inst().getData().getUsers().getElement(param);
	}

	// base
	private UserInfo user;
	private List<QuestHistoryElement> questHistory = new ArrayList<QuestHistoryElement>();
	private Map<String, Long> questCooldownEnd = new HashMap<String, Long>();
	private Map<String, String> variables = new HashMap<String, String>();
	private Map<Integer, UserNpcData> npcs = new HashMap<Integer, UserNpcData>();
	private List<JournalEntry> journal = new ArrayList<JournalEntry>();
	private Boolean journalToggle = false, scoreboardToggle = true;

	QCUser(UserInfo user) {
		this.user = user;
	}

	// get
	public UserInfo getUser() {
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
		for (QuestHistoryElement quest : questHistory) {
			if (quest.getModel().equalsIgnoreCase(modelId)) {
				count++;
			}
		}
		return count;
	}

	/**
	 * @param group the group
	 * @return the size of the completed quest history for the specified group
	 */
	public int getQuestHistorySize(Group group) {
		int count = 0;
		List<String> groupModels = group.getQuests(user.getPlayer());
		for (QuestHistoryElement quest : questHistory) {
			if (groupModels.contains(quest.getModel().toLowerCase())) {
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
	public void addQuestHistory(QuestHistoryElement element) {
		questHistory.add(element);
		pushAsync();
	}

	/**
	 * Remove a model from the quest history
	 * @param modelId the quest model id
	 */
	public void removeQuestHistory(String modelId, boolean push) {
		removeQuestHistory(modelId, Integer.MAX_VALUE, false, push);
	}

	/**
	 * Remove a model from the quest history
	 * @param modelId the quest model id
	 * @param limit the maximum amount of times it can be removed
	 * @param reverseOrder true if we should start by the end
	 */
	public void removeQuestHistory(String modelId, int limit, boolean reverseOrder, boolean push) {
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
	 * @return true if the cooldown is over for the specified model
	 */
	public boolean isCooldownOver(String modelId) {
		Model model = QuestCreator.inst().getModuleManager().getModel(modelId);
		Cooldown cooldown = model.getCooldown(getUser().getPlayer());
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
	public void setCooldownEnd(String modelId, long end) {
		questCooldownEnd.put(modelId, end);
		pushAsync();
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
	 * Get all the modified values for NPCs for this user
	 * @return a map containing the npcs by id
	 */
	public Map<Integer, UserNpcData> getNpcs() {
		return Collections.unmodifiableMap(npcs);
	}

	/**
	 * Get an user-modified NPC by its id
	 * @param id the npc id
	 * @return the npc if has at least one modified value for this user
	 */
	public UserNpcData getNpc(Integer id) {
		return npcs.get(id);
	}

	/**
	 * Update the user-modified NPC
	 * @param id the npc id
	 * @param npc the npc data (null or no modified value = remove)
	 */
	public void updateNpc(Integer id, UserNpcData npc) {
		// remove
		if (npc == null || npc.isEmpty()) {
			if (npcs.containsKey(id)) {
				npcs.remove(id);
				pushAsync();
			}
		}
		// update
		else {
			npcs.put(id, npc);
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
		private final Map<Integer, UserNpcData> npcs;
		private final Boolean journalToggle, scoreboardToggle;
		private JsonData(QCUser user) {
			this.questHistory = user.questHistory;
			this.questCooldownEnd = user.questCooldownEnd;
			this.variables = user.variables;
			this.journal = user.journal;
			this.npcs = user.npcs;
			this.journalToggle = user.journalToggle;
			this.scoreboardToggle = user.scoreboardToggle;
		}
	}

	@Override
	protected final void jsonPull() {
		File file = getBoard().getJsonFile(this);
		JsonData data = Utils.loadFromGson(JsonData.class, file, true, QuestCreator.GSON);
		if (data != null) {
			// make sure values exist
			if (npcs == null) npcs = new HashMap<Integer, UserNpcData>();
			// reset cache
			this.questHistory.clear();
			this.questCooldownEnd.clear();
			this.variables.clear();
			this.npcs.clear();
			this.journal.clear();
			this.journalToggle = false;
			// replace
			this.questHistory.addAll(data.questHistory);
			this.questCooldownEnd.putAll(data.questCooldownEnd);
			this.variables.putAll(data.variables);
			if (data.npcs != null) this.npcs.putAll(data.npcs);
			this.journal.addAll(data.journal);
			this.journalToggle = data.journalToggle;
			if (data.scoreboardToggle != null) this.scoreboardToggle = data.scoreboardToggle;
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
		// reset cache
		this.questHistory.clear();
		this.questCooldownEnd.clear();
		this.variables.clear();
		this.journal.clear();
		this.journalToggle = false;
		// replace
		// quest history
		QuestHistoryElement[] questHistory = PyrCore.UNPRETTY_GSON.fromJson(set.getString("quest_history"), new QuestHistoryElement[0].getClass());
		for (QuestHistoryElement element : questHistory) {
			this.questHistory.add(element);
		}
		// quest cooldown end
		Map<String, String> questCooldownEnd = PyrCore.UNPRETTY_GSON.fromJson(set.getString("quest_cooldown_end"), new HashMap<String, String>().getClass());
		for (String str : questCooldownEnd.keySet()) {
			this.questCooldownEnd.put(str, Long.parseLong(questCooldownEnd.get(str)));
		}
		// variables
		Map<String, String> variables = PyrCore.UNPRETTY_GSON.fromJson(set.getString("variables"), this.variables.getClass());
		this.variables.putAll(variables);
		// npcs
		UserNpcData[] npcs = PyrCore.UNPRETTY_GSON.fromJson(set.getString("npcs"), new UserNpcData[0].getClass());
		for (UserNpcData npc : npcs) {
			this.npcs.put(npc.getId(), npc);
		}
		// journal
		JournalEntry[] journal = PyrCore.UNPRETTY_GSON.fromJson(set.getString("journal"), new JournalEntry[0].getClass());
		for (JournalEntry entry : journal) {
			this.journal.add(entry);
		}
		// booleans
		this.journalToggle = set.getInt("journal_toggle") == 1 ? true : false;
		this.scoreboardToggle = set.getInt("scoreboard_toggle") == 1 ? true : false;
	}

	@Override
	protected Query getMySQLPullQuery() {
		return new Query("SELECT * FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

	@Override
	protected final Query getMySQLPushQuery() {
		// prepare string parameters
		String questHistory = PyrCore.UNPRETTY_GSON.toJson(this.questHistory.toArray(new QuestHistoryElement[this.questHistory.size()]));
		Map<String, String> copy = new HashMap<String, String>();
		for (String id : this.questCooldownEnd.keySet()) {
			copy.put(id, String.valueOf(this.questCooldownEnd.get(id)));
		}
		String questCooldownEnd = PyrCore.UNPRETTY_GSON.toJson(copy);
		String variables = PyrCore.UNPRETTY_GSON.toJson(this.variables);
		String npcs = PyrCore.UNPRETTY_GSON.toJson(this.npcs.values().toArray(new UserNpcData[this.npcs.size()]));
		String journal = PyrCore.UNPRETTY_GSON.toJson(this.journal.toArray(new JournalEntry[this.journal.size()]));
		String journalToggle = this.journalToggle ? "1" : "0";
		String scoreboardToggle = this.scoreboardToggle ? "1" : "0";
		// create query
		return new Query("REPLACE INTO `" + getBoard().getMySQLTable() + "`(`id`,`quest_history`,`quest_cooldown_end`,`variables`,`npcs`,"
				+ "`journal`,`journal_toggle`,`scoreboard_toggle`) VALUES(?,?,?,?,?,?,?,?);",
				getDataId(), questHistory, questCooldownEnd, variables, npcs, journal, journalToggle, scoreboardToggle);
	}

	@Override
	protected final Query getMySQLDeleteQuery() {
		return new Query("DELETE FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

}
