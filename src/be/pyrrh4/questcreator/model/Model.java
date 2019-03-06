package be.pyrrh4.questcreator.model;

import java.io.File;
import java.util.Collection;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.Perm;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.messenger.Text;
import be.pyrrh4.pyrcore.lib.parseable.ContainerParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.container.CPItem;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPLocation;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPPerm;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.util.Cooldown;
import be.pyrrh4.questcreator.model.util.QuestSaving;
import be.pyrrh4.questcreator.parseable.list.LPBranch;
import be.pyrrh4.questcreator.parseable.list.LPCondition;
import be.pyrrh4.questcreator.parseable.list.LPQObject;
import be.pyrrh4.questcreator.parseable.primitive.PPCooldown;

/**
 * Represents the configuration and data of a quest
 */
public class Model extends ContainerParseable {

	// ------------------------------------------------------------
	// Fields
	// ------------------------------------------------------------

	// base
	private File file = null;
	private PPString name = addComponent(new PPString("name", this, null, true, 0, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_NAMELORE.getLines()));
	private PPStringList description = addComponent(new PPStringList("description", this, Utils.emptyList(), false, 1, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_DESCRIPTIONLORE.getLines()));
	private PPString actionbar = addComponent(new PPString("actionbar", this, "&a{quest} &7- Objective : &a{detailed_progression}", false, 2, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ACTIONBARLORE.getLines()));
	// FIXME v5 : add bossbar
	private PPBoolean scoreboardEnable = addComponent(new PPBoolean("scoreboard_enable", this, "false", false, 4, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SCOREBOARDENABLELORE.getLines()));
	private PPBoolean gpsEnable = addComponent(new PPBoolean("gps_enable", this, "false", false, 5, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_GPSENABLELORE.getLines()));
	private PPLocation dynmapMarkerLocation = addComponent(new PPLocation("dynmap_marker_location", this, null, false, 6, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_DYNMAPMARKERLOCATIONLORE.getLines()));

	private CPItem itemAvailable = addComponent(new CPItem("gui.item_available", this, false, 9, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLELORE.getLines()));
	private CPItem itemAvailableCategory = addComponent(new CPItem("gui.item_available_category", this, false, 10, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLECATEGORYLORE.getLines()));
	private CPItem itemProgress = addComponent(new CPItem("gui.item_progress", this, false, 11, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMPROGRESSLORE.getLines()));
	private CPItem itemCooldown = addComponent(new CPItem("gui.item_cooldown", this, false, 12, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNLORE.getLines()));
	private CPItem itemCompleted = addComponent(new CPItem("gui.item_completed", this, false, 13, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOMPLETEDLORE.getLines()));
	private CPItem itemUnavailable = addComponent(new CPItem("gui.item_unavailable", this, false, 14, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMUNAVAILABLELORE.getLines()));

	private PPEnum<QuestSaving> saving = addComponent(new PPEnum<QuestSaving>("saving", this, "ENABLED", QuestSaving.class, "quest saving", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SAVINGLORE.getLines()));
	private PPInteger maxConcurrentInstances = addComponent(new PPInteger("max_concurrent_instances", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESLORE.getLines()));
	private PPBoolean maxConcurrentInstancesQueue = addComponent(new PPBoolean("max_concurrent_instances_queue", this, "false", false, 20, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESQUEUELORE.getLines()));
	private PPInteger minPlayers = addComponent(new PPInteger("min_players", this, "1", 1, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MINPLAYERSLORE.getLines()));
	private PPInteger maxPlayers = addComponent(new PPInteger("max_players", this, "1", 1, Integer.MAX_VALUE, false, 22, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXPLAYERSLORE.getLines()));
	private PPInteger maxCompletions = addComponent(new PPInteger("max_completions", this, "1", 1, Integer.MAX_VALUE, false, 23, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCOMPLETIONSLORE.getLines()));
	private PPBoolean allowStop = addComponent(new PPBoolean("allow_stop", this, "true", false, 24, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ALLOWSTOPLORE.getLines()));
	private PPCooldown cooldown = addComponent(new PPCooldown("cooldown", this, "DISABLED", false, 25, EditorGUI.ICON_COOLDOWN, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNLORE.getLines()));
	private PPInteger timeLimit = addComponent(new PPInteger("time_limit", this, "0", 0, Integer.MAX_VALUE, false, 26, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_TIMELIMITLORE.getLines()));
	private PPBoolean sendStatusMessage = addComponent(new PPBoolean("send_status_message", this, "true", false, 28, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SENDSTATUSMESSAGELORE.getLines()));
	private PPBoolean sendObjectUpdateMessage = addComponent(new PPBoolean("send_object_update_message", this, "true", false, 29, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SENDOBJECTUPDATELORE.getLines()));
	private PPPerm permission = addComponent(new PPPerm("permission", this, null, false, 30, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_PERMISSIONLORE.getLines()));
	private PPStringList restrictedWorlds = addComponent(new PPStringList("restricted_worlds", this, Utils.emptyList(), false, 31, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_RESTRICTEDWORLDSLORE.getLines()));

	private LPCondition startConditions = addComponent(new LPCondition("start_conditions", this, false, 36, EditorGUI.ICON_CONDITION, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_STARTCONDITIONSLORE.getLines()));
	private LPBranch branches = addComponent(new LPBranch("branches", this, false, 37, EditorGUI.ICON_BRANCH, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_BRANCHESLORE.getLines()));
	private LPQObject successObjects = addComponent(new LPQObject("success_objects", this, false, 38, EditorGUI.ICON_OBJECT, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SUCCESSOBJECTSLORE.getLines()));
	private LPQObject failObjects = addComponent(new LPQObject("fail_objects", this, false, 38, EditorGUI.ICON_OBJECT, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_FAILOBJECTSLORE.getLines()));
	private LPQObject cancelObjects = addComponent(new LPQObject("cancel_objects", this, false, 38, EditorGUI.ICON_OBJECT, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_CANCELOBJECTSLORE.getLines()));

	public Model(String id, File file, Parseable parent, String typeName, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, typeName, mandatory, editorSlot, editorIcon, editorDescription);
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

	public CPItem getItemAvailableCategory() {
		return itemAvailableCategory;
	}

	public CPItem getItemProgress() {
		return itemProgress;
	}

	public CPItem getItemCooldown() {
		return itemCooldown;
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

	public PPCooldown getCooldown() {
		return cooldown;
	}

	public Cooldown getCooldown(Player parser) {
		return cooldown.getParsedValue(parser);
	}

	public PPInteger getTimeLimit() {
		return timeLimit;
	}
	// FIXME v5 : new API events (obj prog, cond check, etc)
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

	public PPPerm getPermission() {
		return permission;
	}

	public Perm getPermission(Player parser) {
		return permission.getParsedValue(parser);
	}

	public PPStringList getRestrictedWorlds() {
		return restrictedWorlds;
	}

	public List<String> getRestrictedWorlds(Player parser) {
		return restrictedWorlds.getParsedValue(parser);// FIXME v5 : restricted 'blacklist' worlds, + whitelist (like urpg)
	}

	public LPCondition getStartConditions() {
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

	// category getter
	public Category getCategory(Player leader) {
		for (Category category : QuestCreator.inst().getModelManager().getCategories().values()) {
			if (category.getLastData().getLastError() != null) {
				continue;
			}
			List<String> quests = category.getQuestList(leader);
			if (Utils.containsIgnoreCase(quests, getId())) {
				return category;
			}
		}
		return null;
	}

	// methods
	public ItemData getItem(Player player, ItemData item, Perm itemPerm) {
		return item != null && item.getType() != null && !item.getType().isAir() && item.isEnabled() && (itemPerm != null ? itemPerm.has(player) : true) ? item : null;
	}

	public boolean areStartConditionsValid(Player leader, Collection<Player> allPlayers, boolean forStart) {
		try {
			for (Condition condition : getStartConditions().getElements().values()) {
				Boolean leaderOnly = condition.getCheckLeaderOnly(leader);
				if (leaderOnly == null) return false;
				if (!(leaderOnly ? condition.isValid(leader, leader) : condition.isValid(allPlayers, leader))) {
					if (forStart) {
						Text errorText = condition.getErrorMessage(leader);
						if (errorText != null) errorText.send(leaderOnly ? leader : allPlayers);
					}
					return false;
				}
			}
			return true;
		} catch (Throwable exception) {
			if (forStart) {
				exception.printStackTrace();
				QuestCreator.inst().error("An unknown error occured while checking start conditions for quest model " + getId());
			}
			return false;
		}
	}

	public List<String> getStartConditionsErrors(Player leader, List<Player> allPlayers) {
		try {
			List<String> errors = Utils.emptyList();
			for (Condition condition : getStartConditions().getElements().values()) {
				Boolean leaderOnly = condition.getCheckLeaderOnly(leader);
				if (leaderOnly != null && !(leaderOnly ? condition.isValid(leader, leader) : condition.isValid(allPlayers, leader))) {
					Text errorText = condition.getErrorMessage(leader);
					if (errorText != null) errors.addAll(errorText.getLines());
				}
			}
			return errors;
		} catch (Throwable exception) {
			exception.printStackTrace();
			QuestCreator.inst().error("An unknown error occured while checking start conditions for quest model " + getId());
			return null;
		}
	}

	public void takeStartConditions(Player leader, Collection<Player> allPlayers) {
		for (Condition condition : getStartConditions().getElements().values()) {
			Boolean take = condition.getTakeAfterCompletion(leader);
			if (take != null && take) {
				Boolean leaderOnly = condition.getCheckLeaderOnly(leader);
				if (leaderOnly != null) {
					if (leaderOnly) {
						condition.take(leader, leader);
					} else {
						condition.take(allPlayers, leader);
					}
				}
			}
		}
	}

}
