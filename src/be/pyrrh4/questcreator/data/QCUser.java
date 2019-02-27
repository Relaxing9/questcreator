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
import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.data.DataElement;
import be.pyrrh4.pyrcore.lib.data.mysql.Query;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.category.Category;
import be.pyrrh4.questcreator.model.util.Cooldown;
import be.pyrrh4.questcreator.util.JournalEntry;
import be.pyrrh4.questcreator.util.QuestHistoryElement;

public class QCUser extends DataElement {

	// get
	public static QCUser get(Object param) {
		return QuestCreator.inst().getData().getUsers().getElement(param);
	}

	// base
	private PCUser user;
	private List<QuestHistoryElement> questHistory = new ArrayList<QuestHistoryElement>();
	private Map<String, Long> questCooldownEnd = new HashMap<String, Long>();
	private Map<String, String> variables = new HashMap<String, String>();
	private List<JournalEntry> journal = new ArrayList<JournalEntry>();
	private Boolean journalToggle = false, scoreboardToggle = true;

	QCUser(PCUser user) {
		this.user = user;
	}

	// get
	public PCUser getUser() {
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
	 * @param category the category to check
	 * @return the size of the completed quest history for the specified category
	 */
	public int getQuestHistorySize(Category category) {
		int count = 0;
		List<String> quests = category.getQuestList(user.getPlayer());
		if (quests != null) {
			for (int i = 0; i < quests.size(); ++i) {
				quests.set(i, quests.get(i).toLowerCase());
			}
			for (QuestHistoryElement quest : questHistory) {
				if (quests.contains(quest.getModel().toLowerCase())) {
					count++;
				}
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
		Model model = QuestCreator.inst().getModelManager().getModel(modelId);
		Cooldown cooldown = model.getSettingCooldown("cooldown").getParsed(getUser().getPlayer());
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
		private final Boolean journalToggle, scoreboardToggle;
		private JsonData(QCUser user) {
			this.questHistory = user.questHistory;
			this.questCooldownEnd = user.questCooldownEnd;
			this.variables = user.variables;
			this.journal = user.journal;
			this.journalToggle = user.journalToggle;
			this.scoreboardToggle = user.scoreboardToggle;
		}
	}

	@Override
	protected final void jsonPull() {
		File file = getBoard().getJsonFile(this);
		JsonData data = Utils.loadFromGson(JsonData.class, file, true, QuestCreator.GSON);
		if (data != null) {
			// reset cache
			this.questHistory.clear();
			this.questCooldownEnd.clear();
			this.variables.clear();
			this.journal.clear();
			this.journalToggle = false;
			// replace
			this.questHistory.addAll(data.questHistory);
			this.questCooldownEnd.putAll(data.questCooldownEnd);
			this.variables.putAll(data.variables);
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
		QuestHistoryElement[] questHistory = PyrCore.UNPRETTY_GSON.fromJson(set.getString("quest_history"), new QuestHistoryElement[0].getClass());
		for (QuestHistoryElement element : questHistory) {
			this.questHistory.add(element);
		}
		Map<String, String> questCooldownEnd = PyrCore.UNPRETTY_GSON.fromJson(set.getString("quest_cooldown_end"), new HashMap<String, String>().getClass());
		for (String str : questCooldownEnd.keySet()) {
			this.questCooldownEnd.put(str, Long.parseLong(questCooldownEnd.get(str)));
		}
		Map<String, String> variables = PyrCore.UNPRETTY_GSON.fromJson(set.getString("variables"), this.variables.getClass());
		this.variables.putAll(variables);
		JournalEntry[] journal = PyrCore.UNPRETTY_GSON.fromJson(set.getString("journal"), new JournalEntry[0].getClass());
		for (JournalEntry entry : journal) {
			this.journal.add(entry);
		}
		this.journalToggle = set.getInt("journal_toggle") == 1 ? true : false;
	}

	@Override
	protected Query getMySQLPullQuery() {
		return new Query("SELECT * FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

	@Override
	protected final Query getMySQLPushQuery() {
		String questHistory = PyrCore.UNPRETTY_GSON.toJson(this.questHistory.toArray(new QuestHistoryElement[this.questHistory.size()]));
		Map<String, String> copy = new HashMap<String, String>();
		for (String id : this.questCooldownEnd.keySet()) {
			copy.put(id, String.valueOf(this.questCooldownEnd.get(id)));
		}
		String questCooldownEnd = PyrCore.UNPRETTY_GSON.toJson(copy);
		String variables = PyrCore.UNPRETTY_GSON.toJson(this.variables);
		String journal = PyrCore.UNPRETTY_GSON.toJson(this.journal.toArray(new JournalEntry[this.journal.size()]));
		String journalToggle = this.journalToggle ? "1" : "0";
		return new Query("REPLACE INTO `" + getBoard().getMySQLTable() + "`(`id`,`quest_history`,`quest_cooldown_end`,`variables`,"
				+ "`journal`,`journal_toggle`) VALUES(?,?,?,?,?," + journalToggle + ");", getDataId(), questHistory, questCooldownEnd, variables, journal);
	}

	@Override
	protected final Query getMySQLDeleteQuery() {
		return new Query("DELETE FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

}
