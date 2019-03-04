package be.pyrrh4.questcreator.model;

import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.Perm;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingLocation;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingPerm;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingStringList;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.ItemSetting;
import be.pyrrh4.pyrcore.lib.messenger.Text;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.loadable.QCLoadable;
import be.pyrrh4.questcreator.loadable.setting.SettingCooldown;
import be.pyrrh4.questcreator.loadable.setting.complex.BranchListSetting;
import be.pyrrh4.questcreator.loadable.setting.complex.ConditionListSetting;
import be.pyrrh4.questcreator.loadable.setting.complex.ObjectListSetting;
import be.pyrrh4.questcreator.model.category.Category;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.object.QObject;
import be.pyrrh4.questcreator.model.util.Cooldown;
import be.pyrrh4.questcreator.model.util.QuestSaving;

/**
 * Represents the configuration and data of a quest
 */
public class Model extends QCLoadable<Model> {

	// ------------------------------------------------------------
	// Fields
	// ------------------------------------------------------------

	// base
	private File file = null;

	public Model(String id, File file) {
		super(null, id, true, EditorGUI.ICON_IMPORTANT, Utils.emptyList());
		loadResult().setConfigErrorPrefix(file.getName());
		this.file = file;
		// settings
		registerSetting(new SettingString("name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_NAMELORE.getLines()));
		registerSetting(new SettingStringList("description", Utils.emptyList(), false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_DESCRIPTIONLORE.getLines()));
		registerSetting(new SettingInteger("max_concurrent_instances", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESLORE.getLines()));
		registerSetting(new SettingBoolean("max_concurrent_instances_queue", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCONCURRENTINSTANCESQUEUELORE.getLines()));
		registerSetting(new SettingInteger("min_players", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MINPLAYERSLORE.getLines()));
		registerSetting(new SettingInteger("max_players", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXPLAYERSLORE.getLines()));
		registerSetting(new SettingInteger("max_completions", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_MAXCOMPLETIONSLORE.getLines()));
		registerSetting(new SettingCooldown("cooldown", "DISABLED", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_COOLDOWNLORE.getLines()));
		registerSetting(new SettingInteger("time_limit", "0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_TIMELIMITLORE.getLines()));
		registerSetting(new SettingString("actionbar", "&a{quest} &7- Objective : &a{detailed_progression}", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ACTIONBARLORE.getLines()));
		registerSetting(new SettingBoolean("send_status_message", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SENDSTATUSMESSAGELORE.getLines()));
		registerSetting(new SettingBoolean("send_object_update_message", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SENDOBJECTUPDATELORE.getLines()));
		registerSetting(new SettingStringList("restricted_worlds", Utils.emptyList(), false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_RESTRICTEDWORLDSLORE.getLines()));
		registerSetting(new SettingPerm("permission", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_PERMISSIONLORE.getLines()));
		registerSetting(new SettingBoolean("allow_stop", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ALLOWSTOPLORE.getLines()));
		registerSetting(new ItemSetting(this, "gui.item_available", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLELORE.getLines()));
		registerSetting(new ItemSetting(this, "gui.item_available_category", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMAVAILABLECATEGORYLORE.getLines()));
		registerSetting(new ItemSetting(this, "gui.item_progress", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMPROGRESSLORE.getLines()));
		registerSetting(new ItemSetting(this, "gui.item_cooldown", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOOLDOWNLORE.getLines()));
		registerSetting(new ItemSetting(this, "gui.item_completed", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMCOMPLETEDLORE.getLines()));
		registerSetting(new ItemSetting(this, "gui.item_unavailable", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_ITEMUNAVAILABLELORE.getLines()));
		registerSetting(new SettingBoolean("scoreboard_enable", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SCOREBOARDENABLELORE.getLines()));
		registerSetting(new SettingBoolean("gps_enable", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_GPSENABLELORE.getLines()));
		registerSetting(new SettingLocation("dynmap_marker_location", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_DYNMAPMARKERLOCATIONLORE.getLines()));
		registerSetting(new SettingEnum<QuestSaving>("saving", "ENABLED", false, QuestSaving.class, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SAVINGLORE.getLines()));
		registerSetting(new ConditionListSetting(this, "start_conditions", false, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_STARTCONDITIONSLORE.getLines()));
		registerSetting(new BranchListSetting(this, "branches", false, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_BRANCHESLORE.getLines()));
		registerSetting(new ObjectListSetting(this, "success_objects", false, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_SUCCESSOBJECTSLORE.getLines()));
		registerSetting(new ObjectListSetting(this, "fail_objects", false, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_FAILOBJECTSLORE.getLines()));
		registerSetting(new ObjectListSetting(this, "cancel_objects", false, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_MODEL_CANCELOBJECTSLORE.getLines()));
	}

	// get
	public File getFile() {
		return file;
	}

	public String getName(Player parsing) {
		return getSettingString("name").getParsed(parsing);
	}

	public List<String> getDescription(Player parsing) {
		return getSettingStringList("description").getParsed(parsing);
	}

	public Integer getMaxConcurrentInstances(Player parsing) {
		return getSettingInteger("max_concurrent_instances").getParsed(parsing);
	}

	public Boolean getMaxConcurrentInstancesQueue(Player parsing) {
		return getSettingBoolean("max_concurrent_instances_queue").getParsed(parsing);
	}

	public Integer getMinPlayers(Player parsing) {
		return getSettingInteger("min_players").getParsed(parsing);
	}

	public Integer getMaxPlayers(Player parsing) {
		return getSettingInteger("max_players").getParsed(parsing);
	}

	public Integer getMaxCompletions(Player parsing) {
		return getSettingInteger("max_completions").getParsed(parsing);
	}

	public Cooldown getCooldown(Player parsing) {
		return getSettingCooldown("cooldown").getParsed(parsing);
	}

	public Integer getTimeLimit(Player parsing) {
		return getSettingInteger("time_limit").getParsed(parsing);
	}

	public String getActionbar(Player parsing) {
		return getSettingString("actionbar").getParsed(parsing);
	}

	public Boolean getSendStatusMessage(Player parsing) {
		return getSettingBoolean("send_status_message").getParsed(parsing);
	}

	public Boolean getSendObjectUpdateMessage(Player parsing) {
		return getSettingBoolean("send_object_update_message").getParsed(parsing);
	}

	public List<String> getRestrictedWorlds(Player parsing) {
		return getSettingStringList("restricted_worlds").getParsed(parsing);
	}

	public Perm getPermission(Player parsing) {
		return getSettingPerm("permission").getParsed(parsing);
	}

	public Boolean getAllowStop(Player parser) {
		return getSettingBoolean("allow_stop").getParsed(parser);
	}

	public ItemData getItemAvailable(Player parsing) {
		return getLoadSetting("gui.item_available", ItemSetting.class).getItem(parsing);
	}

	public ItemData getItemAvailableCategory(Player parsing) {
		return getLoadSetting("gui.item_available_category", ItemSetting.class).getItem(parsing);
	}

	public ItemData getItemProgress(Player parsing) {
		return getLoadSetting("gui.item_progress", ItemSetting.class).getItem(parsing);
	}

	public ItemData getItemCooldown(Player parsing) {
		return getLoadSetting("gui.item_cooldown", ItemSetting.class).getItem(parsing);
	}

	public ItemData getItemCompleted(Player parsing) {
		return getLoadSetting("gui.item_completed", ItemSetting.class).getItem(parsing);
	}

	public ItemData getItemUnavailable(Player parsing) {
		return getLoadSetting("gui.item_unavailable", ItemSetting.class).getItem(parsing);
	}

	public Boolean getScoreboardEnable(Player parsing) {
		return getSettingBoolean("scoreboard_enable").getParsed(parsing);
	}

	public Boolean getGpsEnable(Player parsing) {
		return getSettingBoolean("gps_enable").getParsed(parsing);
	}

	public Location getDynmapMarkerLocation(Player parsing) {
		return getSettingLocation("dynmap_marker_location").getParsed(parsing);
	}

	public QuestSaving getSaving(Player parsing) {
		return getSettingEnum("saving", QuestSaving.class).getParsed(parsing);
	}

	public Map<String, Condition> getStartConditions() {
		return getLoadSetting("start_conditions", ConditionListSetting.class).list();
	}

	public Condition getStartCondition(String id) {
		return getStartConditions().get(id);
	}

	public Map<String, Branch> getBranches() {
		return getLoadSetting("branches", BranchListSetting.class).list();
	}

	public Branch getBranch(String id) {
		return getBranches().get(id);
	}

	public Map<String, QObject> getSuccessObjects() {
		return getLoadSetting("success_objects", ObjectListSetting.class).list();
	}

	public Map<String, QObject> getFailObjects() {
		return getLoadSetting("fail_objects", ObjectListSetting.class).list();
	}

	public Map<String, QObject> getCancelObjects() {
		return getLoadSetting("cancel_objects", ObjectListSetting.class).list();
	}

	// category getter
	public Category getCategory(Player leader) {
		for (Category category : QuestCreator.inst().getModelManager().getCategories().values()) {
			if (category.loadResult().getError() != null) {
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
	public ItemData getItem(Player player, String itemId, Perm itemPerm) {
		ItemData item = getLoadSetting("gui." + itemId, ItemSetting.class).getItem(player);
		return item != null && item.getType() != null && !item.getType().isAir() && item.isEnabled() && (itemPerm != null ? itemPerm.has(player) : true) ? item : null;
	}

	public boolean areStartConditionsValid(Player leader, Collection<Player> allPlayers, boolean forStart) {
		try {
			for (Condition condition : getStartConditions().values()) {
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
			for (Condition condition : getStartConditions().values()) {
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
		for (Condition condition : getStartConditions().values()) {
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
