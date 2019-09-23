package com.guillaumevdn.questcreator.module.model;

import java.io.File;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.Perm;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPLocation;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPPerm;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.PoolData;
import com.guillaumevdn.questcreator.data.PoolDataFrame;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.Cooldown;
import com.guillaumevdn.questcreator.module.QuestSaving;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionErrorMessageType;
import com.guillaumevdn.questcreator.module.object.NpcObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.pool.Pool;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.util.parseable.container.CPConditions;
import com.guillaumevdn.questcreator.util.parseable.container.CPConditions.TakeContext;
import com.guillaumevdn.questcreator.util.parseable.list.LPBranch;
import com.guillaumevdn.questcreator.util.parseable.list.LPQObject;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPCooldown;

/**
 * Represents the configuration and data of a quest
 */
public class Model extends ContainerParseable {

	// ------------------------------------------------------------
	// Fields
	// ------------------------------------------------------------

	// base
	private File file = null;
	private PPString name = addComponent(new PPString("name", this, null, true, 0, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_NAMELORE.getLines()));
	private PPStringList description = addComponent(new PPStringList("description", this, Utils.emptyList(), false, 1, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_DESCRIPTIONLORE.getLines()));
	private PPString actionbar = addComponent(new PPString("actionbar", this, "§a{quest} §7- Objective : §a{detailed_progression}", false, 2, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ACTIONBARLORE.getLines()));
	private PPString bossbar = addComponent(new PPString("bossbar", this, "&a{quest} &7- Objective : &a{detailed_progression}", false, 3, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_BOSSBARLORE.getLines()));
	private PPBoolean scoreboardEnable = addComponent(new PPBoolean("scoreboard_enable", this, "false", false, 4, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SCOREBOARDENABLELORE.getLines()));
	private PPBoolean gpsEnable = addComponent(new PPBoolean("gps_enable", this, "false", false, 5, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_GPSENABLELORE.getLines()));
	private PPLocation dynmapMarkerLocation = addComponent(new PPLocation("dynmap_marker_location", this, null, false, 6, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_DYNMAPMARKERLOCATIONLORE.getLines()));

	private PPEnum<QuestSaving> saving = addComponent(new PPEnum<QuestSaving>("saving", this, "ENABLED", QuestSaving.class, "quest saving", false, 9, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SAVINGLORE.getLines()));
	private PPBoolean sendStatusMessage = addComponent(new PPBoolean("send_status_message", this, "true", false, 12, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SENDSTATUSMESSAGELORE.getLines()));
	private PPBoolean sendObjectUpdateMessage = addComponent(new PPBoolean("send_object_update_message", this, "true", false, 13, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SENDOBJECTUPDATELORE.getLines()));
	private PPPerm permission = addComponent(new PPPerm("permission", this, null, false, 14, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_PERMISSIONLORE.getLines()));
	private PPStringList worldWhitelist = addComponent(new PPStringList("world_whitelist", this, Utils.emptyList(), false, 15, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_WORLDWHITELISTLORE.getLines()));
	private PPStringList worldBlacklist = addComponent(new PPStringList("world_blacklist", this, Utils.emptyList(), false, 16, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_WORLDBLACKLISTLORE.getLines()));
	private PPStringList disabledCommands = addComponent(new PPStringList("disabled_commands", this, Utils.emptyList(), false, 17, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_DISABLEDCOMMANDSLORE.getLines()));

	private PPInteger maxConcurrentInstances = addComponent(new PPInteger("max_concurrent_instances", this, "1", -1, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESLORE.getLines()));
	private PPBoolean maxConcurrentInstancesQueue = addComponent(new PPBoolean("max_concurrent_instances_queue", this, "false", false, 19, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESQUEUELORE.getLines()));
	private PPCooldown cooldown = addComponent(new PPCooldown("cooldown", this, "DISABLED", false, 20, EditorGUI.ICON_COOLDOWN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNLORE.getLines()));
	private PPInteger timeLimit = addComponent(new PPInteger("time_limit", this, "0", -1, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_TIMELIMITLORE.getLines()));
	private PPInteger minPlayers = addComponent(new PPInteger("min_players", this, "1", 1, Integer.MAX_VALUE, false, 22, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MINPLAYERSLORE.getLines()));
	private PPInteger maxPlayers = addComponent(new PPInteger("max_players", this, "1", 1, Integer.MAX_VALUE, false, 23, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXPLAYERSLORE.getLines()));
	private PPInteger allowCoopLeaveUntilRemainingCoop = addComponent(new PPInteger("allow_coop_leave_until_remaining_coop", this, "1", 1, Integer.MAX_VALUE, false, 24, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXPLAYERSLORE.getLines()));
	private PPInteger maxCompletions = addComponent(new PPInteger("max_completions", this, "1", -1, Integer.MAX_VALUE, false, 25, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCOMPLETIONSLORE.getLines()));
	private PPBoolean allowStop = addComponent(new PPBoolean("allow_stop", this, "true", false, 26, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ALLOWSTOPLORE.getLines()));
	private PPBoolean cooldownIfLeave = addComponent(new PPBoolean("cooldown_if_leave", this, "false", false, 27, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNIFLEAVE.getLines()));
	private PPEnum<QuestUserRole> completeOnlyForRole = addComponent(new PPEnum<QuestUserRole>("complete_only_for_role", this, null, QuestUserRole.class, "quest user role", false, 28, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_COMPLETEONLYFORROLELORE.getLines()));
	private PPEnum<QuestUserRole> cooldownOnlyForRole = addComponent(new PPEnum<QuestUserRole>("cooldown_only_for_role", this, null, QuestUserRole.class, "quest user role", false, 29, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ONLYFORROLELORE.getLines()));

	private CPItem itemAvailable = addComponent(new CPItem("gui.item_available", this, false, 36, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLELORE.getLines()));
	private CPItem itemProgress = addComponent(new CPItem("gui.item_progress", this, false, 37, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMPROGRESSLORE.getLines()));
	private CPItem itemCooldown = addComponent(new CPItem("gui.item_cooldown", this, false, 38, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNLORE.getLines()));
	private CPItem itemCooldownPool = addComponent(new CPItem("gui.item_cooldown_pool", this, false, 39, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNPOOLLORE.getLines()));
	private CPItem itemCompleted = addComponent(new CPItem("gui.item_completed", this, false, 40, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOMPLETEDLORE.getLines()));
	private CPItem itemUnavailable = addComponent(new CPItem("gui.item_unavailable", this, false, 41, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMUNAVAILABLELORE.getLines()));

	private CPConditions startConditions = addComponent(new CPConditions("start_conditions", this, false, false, 45, EditorGUI.ICON_CONDITION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_STARTCONDITIONSLORE.getLines()));
	private LPBranch branches = addComponent(new LPBranch("branches", this, false, 46, EditorGUI.ICON_BRANCH, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_BRANCHESLORE.getLines()));
	private LPQObject successObjects = addComponent(new LPQObject("success_objects", this, false, 47, EditorGUI.ICON_OBJECT, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SUCCESSOBJECTSLORE.getLines()));
	private LPQObject failObjects = addComponent(new LPQObject("fail_objects", this, false, 48, EditorGUI.ICON_OBJECT, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_FAILOBJECTSLORE.getLines()));
	private LPQObject cancelObjects = addComponent(new LPQObject("cancel_objects", this, false, 49, EditorGUI.ICON_OBJECT, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_MODEL_CANCELOBJECTSLORE.getLines()));

	public Model(String id, File file, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest model", mandatory, editorSlot, editorIcon, editorDescription);
		this.file = file;
	}

	// get
	public File getFile() {
		return file;
	}

	public PPString getName() {
		return name;
	}

	public String getName(Player parser) {
		return name.getParsedValue(parser);
	}

	public PPStringList getDescription() {
		return description;
	}

	public List<String> getDescription(Player parser) {
		return description.getParsedValue(parser);
	}

	public PPString getActionbar() {
		return actionbar;
	}

	public String getActionbar(Player parser) {
		return actionbar.getParsedValue(parser);
	}

	public PPString getBossbar() {
		return bossbar;
	}

	public String getBossbar(Player parser) {
		return bossbar.getParsedValue(parser);
	}

	public PPBoolean getScoreboardEnable() {
		return scoreboardEnable;
	}

	public Boolean getScoreboardEnable(Player parser) {
		return scoreboardEnable.getParsedValue(parser);
	}

	public PPBoolean getGpsEnable() {
		return gpsEnable;
	}

	public Boolean getGpsEnable(Player parser) {
		return gpsEnable.getParsedValue(parser);
	}

	public PPLocation getDynmapMarkerLocation() {
		return dynmapMarkerLocation;
	}

	public Location getDynmapMarkerLocation(Player parser) {
		return dynmapMarkerLocation.getParsedValue(parser);
	}

	public CPItem getItemAvailable() {
		return itemAvailable;
	}

	public CPItem getItemProgress() {
		return itemProgress;
	}

	public CPItem getItemCooldown() {
		return itemCooldown;
	}

	public CPItem getItemCooldownPool() {
		return itemCooldownPool;
	}

	public CPItem getItemCompleted() {
		return itemCompleted;
	}

	public CPItem getItemUnavailable() {
		return itemUnavailable;
	}

	public PPEnum<QuestSaving> getSaving() {
		return saving;
	}

	public QuestSaving getSaving(Player parser) {
		return saving.getParsedValue(parser);
	}

	public PPInteger getMaxConcurrentInstances() {
		return maxConcurrentInstances;
	}

	public Integer getMaxConcurrentInstances(Player parser) {
		return maxConcurrentInstances.getParsedValue(parser);
	}

	public PPBoolean getMaxConcurrentInstancesQueue() {
		return maxConcurrentInstancesQueue;
	}

	public Boolean getMaxConcurrentInstancesQueue(Player parser) {
		return maxConcurrentInstancesQueue.getParsedValue(parser);
	}

	public PPInteger getMinPlayers() {
		return minPlayers;
	}

	public Integer getMinPlayers(Player parser) {
		return minPlayers.getParsedValue(parser);
	}

	public PPInteger getMaxPlayers() {
		return maxPlayers;
	}

	public Integer getMaxPlayers(Player parser) {
		return maxPlayers.getParsedValue(parser);
	}

	public PPInteger getAllowCoopLeaveUntilRemainingCoop() {
		return allowCoopLeaveUntilRemainingCoop;
	}

	public Integer getAllowCoopLeaveUntilRemainingCoop(Player parser) {
		return allowCoopLeaveUntilRemainingCoop.getParsedValue(parser);
	}

	public PPInteger getMaxCompletions() {
		return maxCompletions;
	}

	public Integer getMaxCompletions(Player parser) {
		return maxCompletions.getParsedValue(parser);
	}

	public PPBoolean getAllowStop() {
		return allowStop;
	}

	public Boolean getAllowStop(Player parser) {
		return allowStop.getParsedValue(parser);
	}

	public PPBoolean getCooldownIfLeave() {
		return cooldownIfLeave;
	}

	public Boolean getCooldownIfLeave(Player parser) {
		return cooldownIfLeave.getParsedValue(parser);
	}

	public PPCooldown getCooldown() {
		return cooldown;
	}

	public Cooldown getCooldown(Player parser) {
		return cooldown.getParsedValue(parser);
	}

	public PPEnum<QuestUserRole> getCooldownOnlyForRole() {
		return cooldownOnlyForRole;
	}

	public QuestUserRole getCooldownOnlyForRole(Player parser) {
		return cooldownOnlyForRole.getParsedValue(parser);
	}

	public PPInteger getTimeLimit() {
		return timeLimit;
	}

	public Integer getTimeLimit(Player parser) {
		return timeLimit.getParsedValue(parser);
	}

	public PPBoolean getSendStatusMessage() {
		return sendStatusMessage;
	}

	public Boolean getSendStatusMessage(Player parser) {
		return sendStatusMessage.getParsedValue(parser);
	}

	public PPBoolean getSendObjectUpdateMessage() {
		return sendObjectUpdateMessage;
	}

	public Boolean getSendObjectUpdateMessage(Player parser) {
		return sendObjectUpdateMessage.getParsedValue(parser);
	}

	public PPEnum<QuestUserRole> getCompleteOnlyForRole() {
		return completeOnlyForRole;
	}

	public QuestUserRole getCompleteOnlyForRole(Player parser) {
		return completeOnlyForRole.getParsedValue(parser);
	}

	public PPPerm getPermission() {
		return permission;
	}

	public Perm getPermission(Player parser) {
		return permission.getParsedValue(parser);
	}

	public PPStringList getWorldWhitelist() {
		return worldWhitelist;
	}

	public List<String> getWorldWhitelist(Player parser) {
		return worldWhitelist.getParsedValue(parser);
	}

	public PPStringList getWorldBlacklist() {
		return worldBlacklist;
	}

	public List<String> getWorldBlacklist(Player parser) {
		return worldBlacklist.getParsedValue(parser);
	}

	public boolean isWorldAllowed(String worldName, Player parser) {
		// blacklist
		List<String> black = getWorldBlacklist(parser);
		if (black != null && !black.isEmpty() && Utils.containsIgnoreCase(black, worldName)) {
			return false;
		}
		// has whitelist
		List<String> white = getWorldWhitelist(parser);
		if (white != null && !white.isEmpty()) {
			return Utils.containsIgnoreCase(white, worldName);
		}
		// no whitelist
		return true;
	}

	public PPStringList getDisabledCommands() {
		return disabledCommands;
	}

	public List<String> getDisabledCommands(Player parser) {
		return disabledCommands.getParsedValue(parser);
	}

	public boolean isCommandAllowed(String command, Player parser) {
		command = command.toLowerCase();
		for (String disabledCommand : getDisabledCommands(parser)) {
			if (command.startsWith(disabledCommand.toLowerCase())) {
				return false;
			}
		}
		return true;
	}

	public CPConditions getStartConditions() {
		return startConditions;
	}

	public LPBranch getBranches() {
		return branches;
	}

	public Branch getBranch(String branchId) {
		return branches.getElement(branchId);
	}

	public LPQObject getSuccessObjects() {
		return successObjects;
	}

	public LPQObject getFailObjects() {
		return failObjects;
	}

	public LPQObject getCancelObjects() {
		return cancelObjects;
	}

	public Set<Integer> getAllReferencedNpcs(Player parser) {
		// branches
		Set<Integer> ids = new HashSet<Integer>();
		for (Branch branch : branches.getElements().values()) {
			for (QObject object : branch.getObjects().getElements().values()) {
				if (object instanceof NpcObject) {
					Integer id = ((NpcObject) object).getNpcId(parser);
					if (id != null) {
						ids.add(id);
					}
				}
			}
		}
		// success objects
		for (QObject object : successObjects.getElements().values()) {
			if (object instanceof NpcObject) {
				Integer id = ((NpcObject) object).getNpcId(parser);
				if (id != null) {
					ids.add(id);
				}
			}
		}
		// fail objects
		for (QObject object : failObjects.getElements().values()) {
			if (object instanceof NpcObject) {
				Integer id = ((NpcObject) object).getNpcId(parser);
				if (id != null) {
					ids.add(id);
				}
			}
		}
		// cancel objects
		for (QObject object : cancelObjects.getElements().values()) {
			if (object instanceof NpcObject) {
				Integer id = ((NpcObject) object).getNpcId(parser);
				if (id != null) {
					ids.add(id);
				}
			}
		}
		// done
		return ids;
	}

	/**
	 * @return the quest pool associated with this quest, or null if none
	 */
	public Pool getPool() {
		for (Pool pool : QuestCreator.inst().getModuleManager().getPools().values()) {
			if (pool.getQuests().getElement(id) != null) {
				return pool;
			}
		}
		return null;
	}

	// methods
	public ItemData validateItem(Player player, ItemData item, Perm itemPerm) {
		return item != null && item.getType() != null && !item.getType().isAir() && item.isEnabled() && (itemPerm != null ? itemPerm.has(player) : true) ? item : null;
	}

	public Mat getIcon(Player parser) {
		Mat icon = getIcon(itemAvailable, parser);
		if (icon == null) icon = getIcon(itemProgress, parser);
		if (icon == null) icon = getIcon(itemCooldown, parser);
		if (icon == null) icon = getIcon(itemCooldownPool, parser);
		if (icon == null) icon = getIcon(itemUnavailable, parser);
		if (icon == null) icon = getIcon(itemCompleted, parser);
		return icon;
	}

	private Mat getIcon(CPItem item, Player parser) {
		return item != null ? item.getType(parser) : null;
	}

	public boolean areStartConditionsValid(Player leader, Collection<Player> allPlayers, boolean errorMessage) {
		return startConditions.isValid(leader, allPlayers, errorMessage, null);
	}

	public boolean isPoolValid(QCUser user, Player parser) {
		Pool pool = getPool();
		if (pool != null) {
			// not in any time frame period, we can't start
			Pair<TimeFrame, Period> currentTimePeriod = pool.getFirstCurrentPeriod(parser);
			if (currentTimePeriod == null) {
				return false;
			}
			// no data for the current frame period
			PoolData data = user.getPoolData(pool.getId());
			PoolDataFrame frame = data != null ? data.getFrame(currentTimePeriod.getA().getId()) : null;
			if (frame == null || !frame.getLastPeriod().isStartClose(currentTimePeriod.getB())) {
				return false;
			}
			// no tokens remaining
			int tokens = frame.getTokens(getId());
			if (tokens <= 0) {
				return false;
			}
		}
		// seems good
		return true;
	}

	public Long getPoolRemainingCooldown(QCUser user, Player parser) {
		Pool pool = getPool();
		if (pool != null) {
			// not in any time frame period
			Pair<TimeFrame, Period> currentTimePeriod = pool.getFirstCurrentPeriod(parser);
			if (currentTimePeriod == null) {
				return null;
			}
			// no future time frame period
			Period next = currentTimePeriod.getA().getPeriod(1, parser);
			if (next == null) {
				return null;
			}
			// return cooldown
			return next.getStart() - System.currentTimeMillis();
		}
		// no pool
		return null;
	}

	public List<String> getStartConditionsErrors(Player leader, List<Player> allPlayers) {
		List<Player> coopPlayers = Utils.asList(allPlayers);
		coopPlayers.remove(leader);
		List<String> errors = Utils.emptyList();
		for (Condition condition : startConditions.getConditions().getElements().values()) {
			QuestUserRole restrictedRole = condition.getOnlyForRole(leader);
			if (restrictedRole == null ? condition.isValid(allPlayers, leader, null) : (restrictedRole.equals(QuestUserRole.LEADER) ? condition.isValid(leader, leader, null) : condition.isValid(coopPlayers, leader, null))) {
				Text message = condition.getErrorMessage(leader);
				if (message != null) {
					List<String> lines = message.getLines();
					if (ConditionErrorMessageType.RANDOM.equals(condition.getErrorMessageType(leader))) {
						if (!lines.isEmpty()) {
							errors.add(Utils.random(lines));
						}
					} else {
						errors.addAll(lines);
					}
				}
			}
		}
		return errors;
	}

	public void takeStartConditions(Player leader, Collection<Player> allPlayers) {
		startConditions.take(leader, allPlayers, TakeContext.AFTER_COMPLETION, null);
	}

	// overriden methods
	@Override
	public boolean equals(Object obj) {
		if (obj == null) return false;
		if (this == obj) return true;
		if (!(obj instanceof Model)) return false;
		return ((Model) obj).getId().equals(getId());
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
		return result;
	}

}
