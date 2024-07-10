package com.guillaumevdn.questcreator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.GPluginConfig;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.collection.LowerCaseHashMap;
import com.guillaumevdn.gcore.lib.collection.SortedHashMap;
import com.guillaumevdn.gcore.lib.collection.SortedLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.compatibility.bossbar.BossbarColor;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.exception.ConfigError;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.tuple.Triple;
import com.guillaumevdn.questcreator.api.QCPreReloadElementsEvent;
import com.guillaumevdn.questcreator.data.user.BoardUsersQC;
import com.guillaumevdn.questcreator.data.user.setting.ToggleSetting;
import com.guillaumevdn.questcreator.lib.activator.ActivatorPhysicalStartConfirmGUIElement;
import com.guillaumevdn.questcreator.lib.activator.ActivatorType;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.activator.element.ActivatorsContainer;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.branch.element.GlobalBranches;
import com.guillaumevdn.questcreator.lib.condition.element.GlobalConditions;
import com.guillaumevdn.questcreator.lib.coop.CoopGUICoopElement;
import com.guillaumevdn.questcreator.lib.coop.CoopGUILeaderElement;
import com.guillaumevdn.questcreator.lib.functional.FunctionalModelsContainer;
import com.guillaumevdn.questcreator.lib.group.GroupsContainer;
import com.guillaumevdn.questcreator.lib.gui.RankingGUIElement;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;
import com.guillaumevdn.questcreator.lib.gui.element.GUIsContainer;
import com.guillaumevdn.questcreator.lib.gui.element.item.GlobalGUIItems;
import com.guillaumevdn.questcreator.lib.model.ModelsContainer;
import com.guillaumevdn.questcreator.lib.object.element.GlobalQuestObjects;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.pool.PoolsContainer;
import com.guillaumevdn.questcreator.lib.scoreboard.ScoreboardMode;
import com.guillaumevdn.questcreator.lib.state.StatesContainer;
import com.guillaumevdn.questcreator.lib.time.frame.GlobalTimeFrames;

/**
 * @author GuillaumeVDN
 */
public class ConfigQC extends GPluginConfig {

	public static YMLConfiguration baseConfig;

	// ----- commands aliases
	public static List<String> commandsAliasesActionbar;
	public static List<String> commandsAliasesBossbar;
	public static List<String> commandsAliasesComplete;
	public static List<String> commandsAliasesCompletebranch;
	public static List<String> commandsAliasesCoop;
	public static List<String> commandsAliasesGoto;
	public static List<String> commandsAliasesGPS;
	public static List<String> commandsAliasesIncreaseProgress;
	public static List<String> commandsAliasesEdit;
	public static List<String> commandsAliasesJournal;
	public static List<String> commandsAliasesList;
	public static List<String> commandsAliasesLogspam;
	public static List<String> commandsAliasesMenu;
	public static List<String> commandsAliasesModelVariable;
	public static List<String> commandsAliasesPerformglobalbranch;
	public static List<String> commandsAliasesPerformglobalobject;
	public static List<String> commandsAliasesPoints;
	public static List<String> commandsAliasesProgress;
	public static List<String> commandsAliasesQueue;
	public static List<String> commandsAliasesReload;
	public static List<String> commandsAliasesReset;
	public static List<String> commandsAliasesResetpool;
	public static List<String> commandsAliasesScoreboard;
	public static List<String> commandsAliasesServerVariable;
	public static List<String> commandsAliasesSetpooltokens;
	public static List<String> commandsAliasesStart;
	public static List<String> commandsAliasesState;
	public static List<String> commandsAliasesStop;
	public static List<String> commandsAliasesTitle;
	public static List<String> commandsAliasesUser;
	public static List<String> commandsAliasesVariable;

	// ----- elements/reg
	public static GlobalConditions globalConditions;
	public static GlobalTimeFrames globalTimeFrames;
	public static GlobalGUIItems globalGuiItems;
	public static GlobalBranches globalBranches;
	public static GlobalQuestObjects globalQuestObjects;
	public static SortedLowerCaseHashMap<String> globalVariables;
	public static ModelsContainer models;
	public static FunctionalModelsContainer functionalModels;
	public static ActivatorsContainer activators;
	public static GroupsContainer groups;
	public static Map<ActivatorType, LowerCaseHashMap<ElementActivator>> activatorsByType;
	public static PoolsContainer pools;
	public static StatesContainer states;
	public static GUIsContainer guis;
	public static SortedLowerCaseHashMap<PointsCategory> pointsCategories;

	// ----- delays
	public static int poolsProcessTaskTicks;
	public static int questAutoStartTaskTicks;

	public static int questQueueStartTaskTicks;
	public static int questTimerAsyncTaskTicks;
	public static int questTimerSyncTaskTicks;

	public static int cameraModeTaskTicks;

	public static long inactiveQuestCancelMillis;
	public static int inactiveQuestCancelTaskTicks;

	public static long offlinePlayerDataRemovalMillis;
	public static int offlinePlayerDataRemovalTaskTicks;
	public static int playerPlacedBlocksCacheRemovalMinutes;
	public static long playerPlacedBlocksCacheRemovalMillis;

	public static long particlesUpdateRecalculateTicks;
	public static int particlesUpdateTaskTicks;
	public static int hologramsRecalculateTicks;
	public static int rankingGUIRefreshTicks;

	public static long progressNotifyActionbarLoopMillis;
	public static int progressNotifyActionbarLoopTicks;
	public static long progressNotifyBossbarLoopMillis;
	public static int progressNotifyBossbarLoopTicks;
	public static long progressNotifyTitleLoopMillis;
	public static int progressNotifyTitleLoopTicks;

	public static int scoreboardUpdateTicks;
	public static int gpsUpdateTicks;
	public static boolean gpsEnableDefault;

	public static int guiItemRefreshSecondsQuest;
	public static int guiItemRefreshSecondsQuestCooldown;

	public static long activatorsLocationsCacheRefreshMillis;

	public static long progressLockMaxWaitMainThreadMillis;
	public static long progressLockMaxWaitAsyncThreadMillis;

	public static List<Mat> playerBlocksCacheFilter;

	// ----- log
	public static boolean individualPlayerLogger;
	public static boolean individualQuestLogger;
	public static boolean logCoopInIndividualPlayerLogger;
	public static boolean questsLoggerConsole;
	public static boolean questsLoggerFile;
	public static boolean bungeeLoggerConsole;
	public static boolean bungeeLoggerFile;

	// ----- misc
	public static boolean bungeecord;
	public static int bungeecordDataLoadDelayTicks;
	public static boolean bungeecordSkipUnknownModels;
	// public static int delayLoadingSeconds;
	public static String mainGUI;
	public static SortedHashMap<Integer, String> maxConcurrentQuestsPerPlayer;
	public static boolean concurrentEventProgression;
	public static boolean cameraModeLockView;
	public static List<Integer> timeLimitReminderSeconds;
	public static LowerCaseHashMap<String> defaultVariables;
	public static LowerCaseHashMap<String> serverVariables;
	public static String unknownGlobalVariableResult;
	public static String unknownServerVariableResult;
	public static boolean detailedProgressionNoGroupCompleted;
	public static String defaultActivatorParticleScript;
	public static List<String> disallowedObjectCommands;
	public static int startSplittingDetailedProgressionName;
	public static String dynmapQuestMarkerIcon;
	public static boolean disableAutoParty;
	public static Map<ToggleSetting, Boolean> defaultUserSettings = new HashMap<>(); // initialized here because needed in migration

	public static boolean canHaveMaxConcurrentQuests(OfflinePlayer player, int count) {
		// if empty, assuming true
		if (maxConcurrentQuestsPerPlayer.isEmpty()) {
			return true;
		}
		// otherwise, we'll need to match a certain amount
		for (int key : maxConcurrentQuestsPerPlayer.keySet()) {
			String permission = maxConcurrentQuestsPerPlayer.get(key);
			if (key >= count && (permission == null || PlayerUtils.hasPermission(player, permission))) {
				return true;
			}
		}
		// no key was found ; don't return true, it means that no permission was met OR count >= maximum allowed
		return false;
	}

	// ----- display
	public static boolean progressNotifyLoopActionbar;
	public static boolean progressNotifyLoopBossbar;
	public static boolean progressNotifyLoopTitle;
	public static boolean questProgressNotifyBossbarsDynamicEnabled;
	public static List<Triple<Double, Double, BossbarColor>> questProgressNotifyBossbarsDynamicColors;

	// ----- scoreboard
	public static ScoreboardMode scoreboardMode;
	public static String scoreboardScrollChat;
	public static int scoreboardScrollLines;
	public static boolean stopScoreboardIfNoContent;

	// ----- journal
	public static int hotbarJournalSlot;
	public static String journalAuthor;
	public static String journalTitle;
	public static String journalName;
	public static List<String> journalLore;

	// ----- gui
	public static ClickType guiClickTypeInfo;
	public static ClickType guiClickTypeStart;
	public static ClickType guiClickTypeStartCoop;
	public static ClickType guiClickTypeStop;
	public static ClickType guiClickTypeLeave;
	public static ClickType physicalActivatorGUIClickTypeInfo;
	public static ClickType physicalActivatorGUIClickTypeStart;
	public static ClickType physicalActivatorGUIClickTypeStartCoop;
	public static ClickType physicalActivatorGUIClickTypeStop;
	public static ClickType physicalActivatorGUIClickTypeLeave;

	public static boolean guiConfirmStopQuest;
	public static boolean guiConfirmLeaveCoopQuest;
	public static boolean guiConfirmStartQuest;
	public static boolean guiConfirmStartCoopQuest;
	public static boolean guiConfirmStartQuestAfterActivatorDialog;

	public static boolean guiCloseStartQuest;
	public static boolean physicalActivatorGuiCloseStartQuest;

	public static ElementGUIQC guiActiveQuests;
	public static ActivatorPhysicalStartConfirmGUIElement guiActivatorStartConfirm;
	public static ElementGUIQC guiModelSelect;
	public static ElementGUIQC guiPoolSelect;
	public static ElementGUIQC guiDiverge;

	public static RankingGUIElement guiRanking;

	public static CoopGUILeaderElement guiCoopLeader;
	public static CoopGUICoopElement guiCoopCoop;

	public static ItemStack queueItemNone;
	public static ItemStack queueItemActive;
	public static ItemStack queueItemActiveError;

	// ----- load
	@Override
	protected YMLConfiguration doLoad() throws Throwable {
		baseConfig = QuestCreator.inst().loadConfigurationFile("config.yml");

		// mkdir empty directories since ResourceExtractor only take jar entries
		Stream.of("global_conditions", "global_gui_items", "global_objects", "global_time_frames", "guis", "quest_activators", "quest_groups", "quest_models",
				"quest_models_functional", "quest_pools", "quest_states").forEach(path -> {
					QuestCreator.inst().getDataFile(path).mkdir();
				});

		// commands aliases
		commandsAliasesActionbar = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.actionbar"));
		commandsAliasesBossbar = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.bossbar"));
		commandsAliasesComplete = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.complete"));
		commandsAliasesCompletebranch = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.completebranch"));
		commandsAliasesCoop = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.coop"));
		commandsAliasesEdit = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.edit"));
		commandsAliasesGoto = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.goto"));
		commandsAliasesGPS = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.gps"));
		commandsAliasesIncreaseProgress = CollectionUtils.asLowercaseList(
				baseConfig.readStringList("commands_aliases.increaseprogress", CollectionUtils.asList("increaseprogress", "incprog", "addprog")));
		commandsAliasesJournal = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.journal"));
		commandsAliasesList = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.list"));
		commandsAliasesLogspam = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.logspam"));
		commandsAliasesMenu = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.menu"));
		commandsAliasesModelVariable = CollectionUtils
				.asLowercaseList(baseConfig.readStringList("commands_aliases.modelvariables", CollectionUtils.asList("mvariable", "mvar")));
		commandsAliasesPerformglobalbranch = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.performglobalbranch"));
		commandsAliasesPerformglobalobject = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.performglobalobject"));
		commandsAliasesPoints = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.points"));
		commandsAliasesProgress = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.progress"));
		commandsAliasesQueue = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.queue"));
		commandsAliasesReload = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.reload"));
		commandsAliasesReset = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.reset"));
		commandsAliasesResetpool = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.resetpool"));
		commandsAliasesScoreboard = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.scoreboard"));
		commandsAliasesServerVariable = CollectionUtils
				.asLowercaseList(baseConfig.readStringList("commands_aliases.servervariable", CollectionUtils.asList("svariable", "svar")));
		commandsAliasesSetpooltokens = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.setpooltokens"));
		commandsAliasesStart = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.start"));
		commandsAliasesState = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.state"));
		commandsAliasesStop = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.stop"));
		commandsAliasesTitle = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.title"));
		commandsAliasesUser = CollectionUtils.asLowercaseList(baseConfig.readStringList("commands_aliases.user", CollectionUtils.asList("user", "stats")));
		commandsAliasesVariable = CollectionUtils.asLowercaseList(baseConfig.readMandatoryStringList("commands_aliases.variable"));

		// delays
		poolsProcessTaskTicks = baseConfig.readMandatoryInteger("pools_process_task_ticks");
		questAutoStartTaskTicks = baseConfig.readMandatoryInteger("quest_auto_start_task_ticks");
		questQueueStartTaskTicks = baseConfig.readMandatoryInteger("quest_queue_start_task_ticks");
		questTimerAsyncTaskTicks = baseConfig.readMandatoryInteger("quest_timer_async_task_ticks");
		if (questTimerAsyncTaskTicks <= 0)
			questTimerAsyncTaskTicks = 1;
		questTimerSyncTaskTicks = baseConfig.readMandatoryInteger("quest_timer_sync_task_ticks");
		if (questTimerSyncTaskTicks <= 0)
			questTimerSyncTaskTicks = 1;
		cameraModeTaskTicks = baseConfig.readMandatoryInteger("camera_mode_task_ticks");
		inactiveQuestCancelMillis = baseConfig.readMandatoryLong("inactive_quest_cancel_minutes") * 60L * 20L;
		inactiveQuestCancelTaskTicks = baseConfig.readMandatoryInteger("inactive_quest_cancel_task_ticks");
		offlinePlayerDataRemovalMillis = baseConfig.readMandatoryLong("offline_player_data_removal_days") * 24L * 60L * 60L * 20L;
		offlinePlayerDataRemovalTaskTicks = baseConfig.readMandatoryInteger("offline_player_data_removal_task_ticks");
		playerPlacedBlocksCacheRemovalMinutes = baseConfig.readInteger("player_player_blocks_cache_removal_minutes", 60 * 24 * 30);
		playerPlacedBlocksCacheRemovalMillis = ((long) playerPlacedBlocksCacheRemovalMinutes) * 60L * 1000L;
		particlesUpdateRecalculateTicks = baseConfig.readMandatoryLong("particles_update_recalculate_ticks");
		particlesUpdateTaskTicks = baseConfig.readMandatoryInteger("particles_update_task_ticks");
		hologramsRecalculateTicks = baseConfig.readMandatoryInteger("holograms_recalculate_ticks");
		rankingGUIRefreshTicks = baseConfig.readMandatoryInteger("ranking_gui_refresh_task_minutes") * 60 * 20;
		progressNotifyActionbarLoopMillis = baseConfig.readMandatoryInteger("progress_notify_actionbar_loop_millis");
		progressNotifyActionbarLoopTicks = (int) (progressNotifyActionbarLoopMillis / 50L);
		progressNotifyBossbarLoopMillis = baseConfig.readMandatoryInteger("progress_notify_bossbar_loop_millis");
		progressNotifyBossbarLoopTicks = (int) (progressNotifyBossbarLoopMillis / 50L);
		progressNotifyTitleLoopMillis = baseConfig.readMandatoryInteger("progress_notify_title_loop_millis");
		progressNotifyTitleLoopTicks = (int) (progressNotifyTitleLoopMillis / 50L);
		scoreboardUpdateTicks = baseConfig.readMandatoryInteger("scoreboard_update_ticks");
		gpsUpdateTicks = baseConfig.readMandatoryInteger("gps_update_ticks");
		gpsEnableDefault = baseConfig.readBoolean("gps_enable_default", true);
		guiItemRefreshSecondsQuest = baseConfig.readMandatoryInteger("gui_item_refresh_seconds_quest");
		guiItemRefreshSecondsQuestCooldown = baseConfig.readMandatoryInteger("gui_item_refresh_seconds_quest_cooldown");
		activatorsLocationsCacheRefreshMillis = baseConfig.readDurationMillis("activators_locations_cache_refresh_time", 30000L);
		progressLockMaxWaitMainThreadMillis = baseConfig.readLong("progress_lock_max_wait_main_thread_millis", 15L);
		progressLockMaxWaitAsyncThreadMillis = baseConfig.readLong("progress_lock_max_wait_async_thread_millis", 500L);

		playerBlocksCacheFilter = baseConfig.readSerializedList("player_blocks_cache_filter", new ArrayList<>(), Mat.class);

		// log
		individualPlayerLogger = baseConfig.readMandatoryBoolean("individual_player_logger");
		individualQuestLogger = baseConfig.readMandatoryBoolean("individual_quest_logger");
		logCoopInIndividualPlayerLogger = baseConfig.readMandatoryBoolean("log_coop_in_individual_player_logger");
		questsLoggerConsole = baseConfig.readMandatoryBoolean("quests_logger_console");
		questsLoggerFile = baseConfig.readMandatoryBoolean("quests_logger_file");
		bungeeLoggerConsole = baseConfig.readBoolean("bungee_logger_console", false);
		bungeeLoggerFile = baseConfig.readBoolean("bungee_logger_file", true);

		// misc
		bungeecord = baseConfig.readMandatoryBoolean("bungeecord");
		bungeecordDataLoadDelayTicks = baseConfig.readMandatoryInteger("bungeecord_data_load_delay_ticks");
		bungeecordSkipUnknownModels = baseConfig.readMandatoryBoolean("bungeecord_skip_unknown_models");
		// delayLoadingSeconds = baseConfig.readInteger("delay_loading_seconds", -1);
		mainGUI = baseConfig.readMandatoryString("main_gui");
		maxConcurrentQuestsPerPlayer = SortedHashMap.keySorted();
		for (String line : baseConfig.readMandatoryStringList("max_concurrent_quests_per_player")) {
			String[] split = line.trim().split(",");
			Integer count = NumberUtils.integerOrNull(split[0]);
			if (count == null)
				throw new ConfigError("invalid line '" + line + "' for max_concurrent_quest_per_player");
			String permission = split.length == 1 ? null : split[1].trim();
			maxConcurrentQuestsPerPlayer.put(count, permission);
		}
		concurrentEventProgression = baseConfig.readMandatoryBoolean("concurrent_event_progression");
		cameraModeLockView = baseConfig.readMandatoryBoolean("camera_mode_lock_view");
		timeLimitReminderSeconds = baseConfig.readMandatoryIntegerList("time_limit_reminder_seconds");
		defaultVariables = new LowerCaseHashMap<>(5, 1f);
		YMLConfiguration defaultVariablesConfig = QuestCreator.inst().loadConfigurationFile("default_variables.yml");
		defaultVariablesConfig.readKeysForSection("").forEach(key -> defaultVariables.put(key, defaultVariablesConfig.readMandatoryString(key)));
		serverVariables = new LowerCaseHashMap<>(5, 1f);
		YMLConfiguration serverVariablesConfig = QuestCreator.inst().loadConfigurationFile("server_variables.yml");
		serverVariablesConfig.readKeysForSection("").forEach(key -> serverVariables.put(key, serverVariablesConfig.readMandatoryString(key)));
		unknownGlobalVariableResult = baseConfig.readMandatoryString("unknown_global_variable_result");
		unknownServerVariableResult = baseConfig.readMandatoryString("unknown_server_variable_result");
		detailedProgressionNoGroupCompleted = baseConfig.readMandatoryBoolean("detailed_progression_no_group_completed");
		defaultActivatorParticleScript = baseConfig.readString("default_quest_particle_script", null);
		disallowedObjectCommands = baseConfig.readStringList("disallowed_object_commands", new ArrayList<>()).stream().filter(e -> !e.isEmpty())
				.collect(Collectors.toList());
		startSplittingDetailedProgressionName = baseConfig.readMandatoryInteger("start_splitting_detailed_progression_name");
		dynmapQuestMarkerIcon = baseConfig.readString("dynmap_quest_marker_icon", "exclamation");
		disableAutoParty = baseConfig.readBoolean("disable_auto_party", false);
		defaultUserSettings = new HashMap<>();
		for (ToggleSetting setting : ToggleSetting.values()) {
			defaultUserSettings.put(setting, baseConfig.readBoolean("default_user_settings." + setting.name(), true));
		}

		// display
		progressNotifyLoopActionbar = baseConfig.readMandatoryBoolean("progress_notify_loop_actionbar");
		progressNotifyLoopBossbar = baseConfig.readMandatoryBoolean("progress_notify_loop_bossbar");
		progressNotifyLoopTitle = baseConfig.readMandatoryBoolean("progress_notify_loop_title");
		questProgressNotifyBossbarsDynamicEnabled = baseConfig.readBoolean("quest_progress_notify_bossbars_dynamic_enabled", true);
		questProgressNotifyBossbarsDynamicColors = new ArrayList<>();
		if (baseConfig.contains("quest_progress_notify_bossbars_dynamic_colors")) {
			for (String key : baseConfig.readMandatoryKeysForSection("quest_progress_notify_bossbars_dynamic_colors")) {
				questProgressNotifyBossbarsDynamicColors
						.add(Triple.of(baseConfig.readMandatoryDouble("quest_progress_notify_bossbars_dynamic_colors." + key + ".min"),
								baseConfig.readMandatoryDouble("quest_progress_notify_bossbars_dynamic_colors." + key + ".max"),
								baseConfig.readMandatoryEnum("quest_progress_notify_bossbars_dynamic_colors." + key + ".color", BossbarColor.class)));
			}
		} else {
			questProgressNotifyBossbarsDynamicColors.add(Triple.of(0d, 0.33d, BossbarColor.RED));
			questProgressNotifyBossbarsDynamicColors.add(Triple.of(0.33d, 0.66d, BossbarColor.YELLOW));
			questProgressNotifyBossbarsDynamicColors.add(Triple.of(0.66d, 1d, BossbarColor.GREEN));
		}

		// scoreboard
		scoreboardMode = baseConfig.readMandatoryEnum("scoreboard_mode", ScoreboardMode.class);
		scoreboardScrollChat = baseConfig.readString("scoreboard_scroll_chat", null);
		scoreboardScrollLines = baseConfig.readMandatoryInteger("scoreboard_scroll_lines");
		stopScoreboardIfNoContent = baseConfig.readBoolean("stop_scoreboard_if_no_content", false);

		// journal
		hotbarJournalSlot = baseConfig.readMandatoryInteger("hotbar_journal_slot");
		journalAuthor = baseConfig.readMandatoryString("journal_author");
		journalTitle = baseConfig.readMandatoryString("journal_title");
		journalName = baseConfig.readMandatoryString("journal_name");
		journalLore = baseConfig.readMandatoryStringList("journal_lore");

		// gui
		guiClickTypeInfo = baseConfig.readMandatoryEnum("gui_click_type_info", ClickType.class);
		guiClickTypeStart = baseConfig.readMandatoryEnum("gui_click_type_start", ClickType.class);
		guiClickTypeStartCoop = baseConfig.readMandatoryEnum("gui_click_type_start_coop", ClickType.class);
		guiClickTypeStop = baseConfig.readMandatoryEnum("gui_click_type_stop", ClickType.class);
		guiClickTypeLeave = baseConfig.readMandatoryEnum("gui_click_type_leave", ClickType.class);
		physicalActivatorGUIClickTypeInfo = baseConfig.readMandatoryEnum("physical_activator_gui_click_type_info", ClickType.class);
		physicalActivatorGUIClickTypeStart = baseConfig.readMandatoryEnum("physical_activator_gui_click_type_start", ClickType.class);
		physicalActivatorGUIClickTypeStartCoop = baseConfig.readMandatoryEnum("physical_activator_gui_click_type_start_coop", ClickType.class);
		physicalActivatorGUIClickTypeStop = baseConfig.readMandatoryEnum("physical_activator_gui_click_type_stop", ClickType.class);
		physicalActivatorGUIClickTypeLeave = baseConfig.readMandatoryEnum("physical_activator_gui_click_type_leave", ClickType.class);

		guiConfirmStopQuest = baseConfig.readMandatoryBoolean("confirm_gui.on_stop_quest");
		guiConfirmLeaveCoopQuest = baseConfig.readMandatoryBoolean("confirm_gui.on_leave_coop_quest");
		guiConfirmStartQuest = baseConfig.readMandatoryBoolean("confirm_gui.on_start_quest");
		guiConfirmStartCoopQuest = baseConfig.readMandatoryBoolean("confirm_gui.on_start_coop_quest");
		guiConfirmStartQuestAfterActivatorDialog = baseConfig.readMandatoryBoolean("confirm_gui.on_start_quest_after_activator_dialog");

		guiCloseStartQuest = baseConfig.readBoolean("gui_close_start_quest", false);
		physicalActivatorGuiCloseStartQuest = baseConfig.readBoolean("physical_activator_gui_close_start_quest", false);

		queueItemNone = baseConfig.readMandatoryItemStack("queue_item_none");
		queueItemActive = baseConfig.readMandatoryItemStack("queue_item_active");
		queueItemActiveError = baseConfig.readMandatoryItemStack("queue_item_active_error");

		// initialize elements containers
		globalConditions = new GlobalConditions();
		globalTimeFrames = new GlobalTimeFrames();
		globalGuiItems = new GlobalGUIItems();
		globalBranches = new GlobalBranches();
		globalQuestObjects = new GlobalQuestObjects();
		globalVariables = SortedLowerCaseHashMap.keySorted();
		models = new ModelsContainer();
		functionalModels = new FunctionalModelsContainer();
		activators = new ActivatorsContainer();
		activatorsByType = new HashMap<>();
		groups = new GroupsContainer();
		pools = new PoolsContainer();
		states = new StatesContainer();
		guis = new GUIsContainer();
		pointsCategories = SortedLowerCaseHashMap.keySorted();

		// delay loading ?
		if (QuestCreator.inst().isReloading()) { // don't wait for anything on internal reload
			QuestCreator.inst().getConfiguration().loadElements();
			QuestCreator.inst().wereElementsLoaded = true;
		} else {
			List<Plugin> awaitingPlugins = QuestCreator.inst().getIntegrations()
					.streamResultValues(str -> str.map(integ -> integ.getPlugin()).filter(pl -> pl != null && !pl.isEnabled()).collect(Collectors.toList()));
			if (!awaitingPlugins.isEmpty()) {
				QuestCreator.inst().getMainLogger()
						.warning("Waiting for " + (awaitingPlugins.size() > 1 ? "those integrated plugins" : "this integrated plugin")
								+ " to be enabled before loading elements : "
								+ StringUtils.toTextString(", ", awaitingPlugins.stream().map(pl -> pl.getName())));

				// sync tasks are only executed once the server finishes loading ; so wait for everything else to load before loading QC
				QuestCreator.inst().operateSyncLater(() -> {
					// warn about plugins that are still not enabled
					List<Plugin> stillAwaiting = awaitingPlugins.stream().filter(pl -> !pl.isEnabled()).collect(Collectors.toList());
					if (stillAwaiting.isEmpty()) {
						QuestCreator.inst().getMainLogger().info("Server finished loading, now loading elements, all integrated plugins are now enabled");
					} else {
						QuestCreator.inst().getMainLogger()
								.error("Server finished loading, now loading elements, but " + (stillAwaiting.size() > 1 ? "those plugins" : "this plugin")
										+ " is still not enabled, the integration might not work properly : "
										+ StringUtils.toTextString(", ", stillAwaiting.stream().map(pl -> pl.getName())) + ".");
					}

					// load elements
					QuestCreator.inst().getConfiguration().loadElements();
					QuestCreator.inst().wereElementsLoaded = true;

					// post loading
					QuestCreator.inst().postElementsLoading();

					// and pull online users now
					BoardUsersQC.inst().pullOnline();
				}, null, 1);
			} else {
				QuestCreator.inst().getConfiguration().loadElements();
				QuestCreator.inst().wereElementsLoaded = true;
			}
		}

		return baseConfig;
	}

	private void loadElements() throws Throwable {
		// call qc reload event to register custom types
		Bukkit.getPluginManager().callEvent(new QCPreReloadElementsEvent());

		// then load elements
		globalConditions.load();
		globalTimeFrames.load();
		globalGuiItems.load();
		globalBranches.load();
		globalQuestObjects.load();
		YMLConfiguration globalVariablesConfig = QuestCreator.inst().loadConfigurationFile("global_variables.yml");
		globalVariablesConfig.readKeysForSection("").forEach(key -> globalVariables.put(key, globalVariablesConfig.readMandatoryString(key)));
		models.load();
		functionalModels.load();
		activators.load();
		ActivatorTypes.inst().values().forEach(type -> activatorsByType.put(type, new LowerCaseHashMap<>(5, 1f)));
		;
		activators.values().forEach(activator -> activatorsByType.get(activator.getType()).put(activator.getId(), activator));
		groups.load();
		pools.load();
		states.load();
		guis.load();
		YMLConfiguration pointsCategoriesConfig = QuestCreator.inst().loadConfigurationFile("points_categories.yml");
		pointsCategoriesConfig.readKeysForSection("")
				.forEach(key -> pointsCategories.put(key, new PointsCategory(key, pointsCategoriesConfig.readMandatoryString(key + ".name"))));

		guiActiveQuests = ConfigGCore.loadGUI(QuestCreator.inst(), "guis/SYSTEM_active_quests.yml", (file, id) -> new ElementGUIQC(file, id));
		guiActivatorStartConfirm = ConfigGCore.loadGUI(QuestCreator.inst(), "guis/SYSTEM_activator_start_confirm.yml",
				(file, id) -> new ActivatorPhysicalStartConfirmGUIElement(file, id));
		guiModelSelect = ConfigGCore.loadGUI(QuestCreator.inst(), "guis/SYSTEM_select_model.yml", (file, id) -> new ElementGUIQC(file, id));
		guiPoolSelect = ConfigGCore.loadGUI(QuestCreator.inst(), "guis/SYSTEM_select_pool.yml", (file, id) -> new ElementGUIQC(file, id));
		guiDiverge = ConfigGCore.loadGUI(QuestCreator.inst(), "guis/SYSTEM_diverge.yml", (file, id) -> new ElementGUIQC(file, id));
		guiRanking = ConfigGCore.loadGUI(QuestCreator.inst(), "guis/SYSTEM_ranking.yml", (file, id) -> new RankingGUIElement(file, id));
		guiCoopLeader = ConfigGCore.loadGUI(QuestCreator.inst(), "guis/SYSTEM_coop_leader.yml", (file, id) -> new CoopGUILeaderElement(file, id));
		guiCoopCoop = ConfigGCore.loadGUI(QuestCreator.inst(), "guis/SYSTEM_coop_coop.yml", (file, id) -> new CoopGUICoopElement(file, id));
	}

}
