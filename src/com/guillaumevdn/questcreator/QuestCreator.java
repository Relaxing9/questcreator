package com.guillaumevdn.questcreator;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.command.CommandRoot;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.command.ParamParser;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.data.DataManager.BackEnd;
import com.guillaumevdn.gcore.lib.parseable.placeholder.PlaceholderParser;
import com.guillaumevdn.gcore.lib.parseable.placeholder.SimplePlaceholderParser;
import com.guillaumevdn.gcore.lib.util.ServerVersion;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.libs.com.google.gson.Gson;
import com.guillaumevdn.gcore.libs.me.cybermaxke.enderbox.api.resource.ResourceExtractor;
import com.guillaumevdn.gcore.libs.org.apache.commons.io.FileUtils;
import com.guillaumevdn.questcreator.commands.ArgActionbar;
import com.guillaumevdn.questcreator.commands.ArgBossbar;
import com.guillaumevdn.questcreator.commands.ArgEdit;
import com.guillaumevdn.questcreator.commands.ArgGoto;
import com.guillaumevdn.questcreator.commands.ArgInvite;
import com.guillaumevdn.questcreator.commands.ArgJournal;
import com.guillaumevdn.questcreator.commands.ArgList;
import com.guillaumevdn.questcreator.commands.ArgMenu;
import com.guillaumevdn.questcreator.commands.ArgProgress;
import com.guillaumevdn.questcreator.commands.ArgQueue;
import com.guillaumevdn.questcreator.commands.ArgRanking;
import com.guillaumevdn.questcreator.commands.ArgReset;
import com.guillaumevdn.questcreator.commands.ArgResetnpcs;
import com.guillaumevdn.questcreator.commands.ArgResetpool;
import com.guillaumevdn.questcreator.commands.ArgRoot;
import com.guillaumevdn.questcreator.commands.ArgScoreboard;
import com.guillaumevdn.questcreator.commands.ArgSetcompleted;
import com.guillaumevdn.questcreator.commands.ArgStart;
import com.guillaumevdn.questcreator.commands.ArgStats;
import com.guillaumevdn.questcreator.commands.ArgStop;
import com.guillaumevdn.questcreator.commands.ArgSystem;
import com.guillaumevdn.questcreator.commands.ArgVariable;
import com.guillaumevdn.questcreator.data.QCDataManager;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.integration.advancedmobarena.AdvancedMobArenaIntegration;
import com.guillaumevdn.questcreator.integration.autosell.AutoSellIntegration;
import com.guillaumevdn.questcreator.integration.citizens.CitizensIntegration;
import com.guillaumevdn.questcreator.integration.deluxechat.DeluxeChatIntegration;
import com.guillaumevdn.questcreator.integration.dungeonsxl.DungeonsXLIntegration;
import com.guillaumevdn.questcreator.integration.dynmap.DynmapIntegration;
import com.guillaumevdn.questcreator.integration.featherboard.FeatherBoardIntegration;
import com.guillaumevdn.questcreator.integration.gps.GPSIntegration;
import com.guillaumevdn.questcreator.integration.heroes.HeroesIntegration;
import com.guillaumevdn.questcreator.integration.jobsreborn.JobsRebornIntegration;
import com.guillaumevdn.questcreator.integration.magic.MagicIntegration;
import com.guillaumevdn.questcreator.integration.mcmmo.McMMOIntegration;
import com.guillaumevdn.questcreator.integration.mcrpg.McRPGIntegration;
import com.guillaumevdn.questcreator.integration.mmoitems.MMOItemsIntegration;
import com.guillaumevdn.questcreator.integration.mythicmobs.MythicMobsIntegration;
import com.guillaumevdn.questcreator.integration.nuvotifier.NuVotifierIntegration;
import com.guillaumevdn.questcreator.integration.phatloots.PhatLootsIntegration;
import com.guillaumevdn.questcreator.integration.placeholderapi.PlaceholderAPIIntegration;
import com.guillaumevdn.questcreator.integration.quantumrpg.QuantumRPGIntegration;
import com.guillaumevdn.questcreator.integration.racesofthana.RacesOfThanaIntegration;
import com.guillaumevdn.questcreator.integration.skillapi.SkillAPIIntegration;
import com.guillaumevdn.questcreator.integration.votingplugin.VotingPluginIntegration;
import com.guillaumevdn.questcreator.integration.worldedit.WorldEditIntegration;
import com.guillaumevdn.questcreator.integration.worldguard.WorldGuardIntegration;
import com.guillaumevdn.questcreator.integration.worldguard.WorldGuardIntegration113;
import com.guillaumevdn.questcreator.integration.worldguard.WorldGuardIntegrationLegacy;
import com.guillaumevdn.questcreator.listeners.BlockBreakEventsRegular;
import com.guillaumevdn.questcreator.listeners.BlockEvents;
import com.guillaumevdn.questcreator.listeners.EntityEvents;
import com.guillaumevdn.questcreator.listeners.Events_1_9_4;
import com.guillaumevdn.questcreator.listeners.Events_pre_1_12;
import com.guillaumevdn.questcreator.listeners.ItemEvents;
import com.guillaumevdn.questcreator.listeners.NpcEvents;
import com.guillaumevdn.questcreator.listeners.PlayerEvents;
import com.guillaumevdn.questcreator.listeners.ProjectileEvents;
import com.guillaumevdn.questcreator.listeners.QuestEvents;
import com.guillaumevdn.questcreator.listeners.VehicleEvents;
import com.guillaumevdn.questcreator.module.ModuleManager;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.pool.Pool;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.module.quest.Quest.PauseResult;
import com.guillaumevdn.questcreator.module.quest.QuestManager;
import com.guillaumevdn.questcreator.task.ActionbarUpdateTask;
import com.guillaumevdn.questcreator.task.CameraModeTask;
import com.guillaumevdn.questcreator.task.CitizensGoalsCleanupTask;
import com.guillaumevdn.questcreator.task.ParticlesUpdateTask;
import com.guillaumevdn.questcreator.task.ParticlesUpdateTask114;
import com.guillaumevdn.questcreator.task.PoolsStartTask;
import com.guillaumevdn.questcreator.task.QuestQueuesStartTask;
import com.guillaumevdn.questcreator.task.QuestTimerUpdateTask;
import com.guillaumevdn.questcreator.task.QuestsCancelTask;
import com.guillaumevdn.questcreator.task.QuestsStartTask;
import com.guillaumevdn.questcreator.util.AdapterFollowedObjectData;
import com.guillaumevdn.questcreator.util.AdapterObjectProgression;
import com.guillaumevdn.questcreator.util.AdapterQuestObjectType;
import com.guillaumevdn.questcreator.util.DescUtils;
import com.guillaumevdn.questcreator.util.DescUtils.DescType;
import com.guillaumevdn.questcreator.util.FollowedObjectData;
import com.guillaumevdn.questcreator.util.JournalUtils;

// TODO : later for NPCs, particles patterns (such as SupremeShops)
// TODO : when it's not a player action and the progress is only 1 and we're in the GUI, don't display 0/1 somehow (add option in locale)
// TODO : editor : allow ids edition (for objects and branches as well, and for quests)
// TODO : object 'SERVER_STRUCTURE_PASTE' (command /qc savestructure --id [id] --saveair, to structure files)
public class QuestCreator extends GPlugin {

	// ----------------------------------------------------------------------
	// Instance
	// ----------------------------------------------------------------------

	private static QuestCreator instance;

	/**
	 * @return the plugin instance
	 */
	public static QuestCreator inst() {
		return instance;
	}

	public QuestCreator() {
		instance = this;
	}

	// ----------------------------------------------------------------------
	// Integration
	// ----------------------------------------------------------------------

	// fields
	private AdvancedMobArenaIntegration integrationAdvancedMobArena = null;
	private AutoSellIntegration integrationAutoSell = null;
	private BlockBreakEventsRegular blockBreakRegularListeners = new BlockBreakEventsRegular();
	private CitizensIntegration integrationCitizens = null;
	private DeluxeChatIntegration integrationDeluxeChat = null;
	private DungeonsXLIntegration integrationDungeonsXL = null;
	private DynmapIntegration integrationDynmap = null;
	private FeatherBoardIntegration integrationFeatherBoard = null;
	private GPSIntegration integrationGPS = null;
	private HeroesIntegration integrationHeroes = null;
	private JobsRebornIntegration integrationJobsReborn = null;
	private MagicIntegration integrationMagic = null;
	private McMMOIntegration integrationMcMMO = null;
	private McRPGIntegration integrationMcRPG = null;
	private MMOItemsIntegration integrationMMOItems = null;
	private MythicMobsIntegration integrationMythicMobs = null;
	private NuVotifierIntegration integrationNuVotifier = null;
	private PhatLootsIntegration integrationPhatLoots = null;
	private PlaceholderAPIIntegration integrationPlaceholderAPI = null;
	private QuantumRPGIntegration integrationQuantumRPG = null;
	private RacesOfThanaIntegration integrationRacesOfThana = null;
	private SkillAPIIntegration integrationSkillAPI = null;
	private VotingPluginIntegration integrationVotingPlugin = null;
	private WorldEditIntegration integrationWorldEdit = null;
	private WorldGuardIntegration integrationWorldGuard = null;

	// integration getters
	public AdvancedMobArenaIntegration getIntegrationAdvancedMobArena() {
		return integrationAdvancedMobArena;
	}

	public void setIntegrationAdvancedMobArena(AdvancedMobArenaIntegration integrationAdvancedMobArena) {
		this.integrationAdvancedMobArena = integrationAdvancedMobArena;
	}

	public AutoSellIntegration getIntegrationAutoSell() {
		return integrationAutoSell;
	}

	public void setIntegrationAutoSell(AutoSellIntegration integrationAutoSell) {
		this.integrationAutoSell = integrationAutoSell;
	}

	public BlockBreakEventsRegular getBlockBreakRegularListeners() {
		return blockBreakRegularListeners;
	}

	public CitizensIntegration getIntegrationCitizens() {
		return integrationCitizens;
	}

	public void setIntegrationCitizens(CitizensIntegration integrationCitizens) {
		this.integrationCitizens = integrationCitizens;
	}

	public DeluxeChatIntegration getIntegrationDeluxeChat() {
		return integrationDeluxeChat;
	}

	public void setIntegrationDeluxeChat(DeluxeChatIntegration integrationDeluxeChat) {
		this.integrationDeluxeChat = integrationDeluxeChat;
	}

	public DungeonsXLIntegration getIntegrationDungeonsXL() {
		return integrationDungeonsXL;
	}

	public void setIntegrationDungeonsXL(DungeonsXLIntegration integrationDungeonsXL) {
		this.integrationDungeonsXL = integrationDungeonsXL;
	}

	public DynmapIntegration getIntegrationDynmap() {
		return integrationDynmap;
	}

	public void setIntegrationDynmap(DynmapIntegration integrationDynmap) {
		this.integrationDynmap = integrationDynmap;
	}

	public FeatherBoardIntegration getIntegrationFeatherBoard() {
		return integrationFeatherBoard;
	}

	public void setIntegrationFeatherBoard(FeatherBoardIntegration integrationFeatherBoard) {
		this.integrationFeatherBoard = integrationFeatherBoard;
	}

	public GPSIntegration getIntegrationGPS() {
		return integrationGPS;
	}

	public void setIntegrationGPS(GPSIntegration integrationGPS) {
		this.integrationGPS = integrationGPS;
	}

	public HeroesIntegration getIntegrationHeroes() {
		return integrationHeroes;
	}

	public void setIntegrationHeroes(HeroesIntegration integrationHeroes) {
		this.integrationHeroes = integrationHeroes;
	}

	public JobsRebornIntegration getIntegrationJobsReborn() {
		return integrationJobsReborn;
	}

	public void setIntegrationJobsReborn(JobsRebornIntegration integrationJobsReborn) {
		this.integrationJobsReborn = integrationJobsReborn;
	}

	public MagicIntegration getIntegrationMagic() {
		return integrationMagic;
	}

	public void setIntegrationMagic(MagicIntegration integrationMagic) {
		this.integrationMagic = integrationMagic;
	}

	public McMMOIntegration getIntegrationMcMMO() {
		return integrationMcMMO;
	}

	public void setIntegrationMcMMO(McMMOIntegration integrationMcMMO) {
		this.integrationMcMMO = integrationMcMMO;
	}

	public McRPGIntegration getIntegrationMcRPG() {
		return integrationMcRPG;
	}

	public void setIntegrationMcRPG(McRPGIntegration integrationMcRPG) {
		this.integrationMcRPG = integrationMcRPG;
	}

	public MMOItemsIntegration getIntegrationMMOItems() {
		return integrationMMOItems;
	}

	public void setIntegrationMMOItems(MMOItemsIntegration integrationMMOItems) {
		this.integrationMMOItems = integrationMMOItems;
	}

	public MythicMobsIntegration getIntegrationMythicMobs() {
		return integrationMythicMobs;
	}

	public void setIntegrationMythicMobs(MythicMobsIntegration integrationMythicMobs) {
		this.integrationMythicMobs = integrationMythicMobs;
	}

	public NuVotifierIntegration getIntegrationNuVotifier() {
		return integrationNuVotifier;
	}

	public void setIntegrationNuVotifier(NuVotifierIntegration integrationNuVotifier) {
		this.integrationNuVotifier = integrationNuVotifier;
	}

	public PhatLootsIntegration getIntegrationPhatLoots() {
		return integrationPhatLoots;
	}

	public void setIntegrationPhatLoots(PhatLootsIntegration integrationPhatLoots) {
		this.integrationPhatLoots = integrationPhatLoots;
	}

	public PlaceholderAPIIntegration getIntegrationPlaceholderAPI() {
		return integrationPlaceholderAPI;
	}

	public void setIntegrationPlaceholderAPI(PlaceholderAPIIntegration integrationPlaceholderAPI) {
		this.integrationPlaceholderAPI = integrationPlaceholderAPI;
	}

	public QuantumRPGIntegration getIntegrationQuantumRPG() {
		return integrationQuantumRPG;
	}

	public void setIntegrationQuantumRPG(QuantumRPGIntegration integrationQuantumRPG) {
		this.integrationQuantumRPG = integrationQuantumRPG;
	}

	public RacesOfThanaIntegration getIntegrationRacesOfThana() {
		return integrationRacesOfThana;
	}

	public void setIntegrationRacesOfThana(RacesOfThanaIntegration integrationRacesOfThana) {
		this.integrationRacesOfThana = integrationRacesOfThana;
	}

	public SkillAPIIntegration getIntegrationSkillAPI() {
		return integrationSkillAPI;
	}

	public void setIntegrationSkillAPI(SkillAPIIntegration integrationSkillAPI) {
		this.integrationSkillAPI = integrationSkillAPI;
	}

	public VotingPluginIntegration getIntegrationVotingPlugin() {
		return integrationVotingPlugin;
	}

	public void setIntegrationVotingPlugin(VotingPluginIntegration integrationVotingPlugin) {
		this.integrationVotingPlugin = integrationVotingPlugin;
	}

	public WorldEditIntegration getIntegrationWorldEdit() {
		return integrationWorldEdit;
	}

	public void setIntegrationWorldEdit(WorldEditIntegration integrationWorldEdit) {
		this.integrationWorldEdit = integrationWorldEdit;
	}

	public WorldGuardIntegration getIntegrationWorldGuard() {
		return integrationWorldGuard;
	}

	public void setIntegrationWorldGuard(WorldGuardIntegration integrationWorldGuard) {
		this.integrationWorldGuard = integrationWorldGuard;
	}

	// methods
	private void initializeIntegration() {
		registerPluginIntegration("AdvancedMobArena", AdvancedMobArenaIntegration.class);
		registerPluginIntegration("AutoSell", AutoSellIntegration.class);
		registerPluginIntegration("Citizens", CitizensIntegration.class);
		registerPluginIntegration("DeluxeChat", DeluxeChatIntegration.class);
		registerPluginIntegration("DungeonsXL", DungeonsXLIntegration.class);
		registerPluginIntegration("dynmap", DynmapIntegration.class);
		registerPluginIntegration("FeatherBoard", FeatherBoardIntegration.class);
		registerPluginIntegration("GPS", GPSIntegration.class);
		registerPluginIntegration("Heroes", HeroesIntegration.class);
		registerPluginIntegration("Jobs", JobsRebornIntegration.class);
		registerPluginIntegration("Magic", MagicIntegration.class);
		registerPluginIntegration("mcMMO", McMMOIntegration.class);
		registerPluginIntegration("McRPG", McRPGIntegration.class);
		registerPluginIntegration("MMOItems", MMOItemsIntegration.class);
		registerPluginIntegration("MythicMobs", MythicMobsIntegration.class);
		registerPluginIntegration("NuVotifier", NuVotifierIntegration.class);
		registerPluginIntegration("PhatLoots", PhatLootsIntegration.class);
		registerPluginIntegration("PlaceholderAPI", PlaceholderAPIIntegration.class);
		registerPluginIntegration("QuantumRPG", QuantumRPGIntegration.class);
		registerPluginIntegration("RacesOfThana", RacesOfThanaIntegration.class);
		registerPluginIntegration("SkillAPI", SkillAPIIntegration.class);
		registerPluginIntegration("VotingPlugin", VotingPluginIntegration.class);
		registerPluginIntegration("WorldEdit", WorldEditIntegration.class);
		registerPluginIntegration("WorldGuard", ServerVersion.IS_1_13 ? WorldGuardIntegration113.class : WorldGuardIntegrationLegacy.class);
	}

	// ----------------------------------------------------------------------
	// Fields
	// ----------------------------------------------------------------------

	// static fields
	public static final ParamParser<Model> MODEL_PARSER = new ParamParser<Model>() {
		@Override
		public Model parse(CommandSender sender, Param parameter, String value) {
			// doesn't exist (try id then name)
			Model model = QuestCreator.inst().getModuleManager().getModel(value);
			if (model == null) {
				model = QuestCreator.inst().getModuleManager().getModelByName(value, sender instanceof Player ? (Player) sender : null);
			}
			if (model == null) {
				QCLocale.MSG_QUESTCREATOR_INVALIDMODELPARAM.send(sender, "{parameter}", "-" + parameter.toString(), "{value}", value);
				return null;
			}
			// exists
			return model;
		}
	};

	public static final ParamParser<Pool> POOL_PARSER = new ParamParser<Pool>() {
		@Override
		public Pool parse(CommandSender sender, Param parameter, String value) {
			// doesn't exist
			Pool pool = QuestCreator.instance.getModuleManager().getPool(value);
			if (pool == null) {
				QCLocale.MSG_QUESTCREATOR_INVALIDPOOLPARAM.send(sender, "{parameter}", "-" + parameter.toString(), "{value}", value);
				return null;
			}
			// exists
			return pool;
		}
	};

	public static final Comparator<Quest> QUEST_START_DATE_SORTER = new Comparator<Quest>() {
		@Override
		public int compare(Quest o1, Quest o2) {
			return Long.compare(o1.getStarted(), o2.getStarted());
		}
	};

	// storage
	public static final Gson GSON = Utils.createGsonBuilder()
			.registerTypeAdapter(QObjectType.class, new AdapterQuestObjectType())
			.registerTypeAdapter(ObjectProgression.class, new AdapterObjectProgression())
			.registerTypeAdapter(FollowedObjectData.class, new AdapterFollowedObjectData())
			.setPrettyPrinting()
			.create();

	public static final Gson UNPRETTY_GSON = Utils.createGsonBuilder()
			.registerTypeAdapter(QObjectType.class, new AdapterQuestObjectType())
			.registerTypeAdapter(ObjectProgression.class, new AdapterObjectProgression())
			.registerTypeAdapter(FollowedObjectData.class, new AdapterFollowedObjectData())
			.create();

	// managers
	private ModuleManager modelManager = null;
	private QuestManager questManager = null;
	private JournalUtils journalUtils = null;

	// misc
	private boolean pluginLog = false;
	private boolean consolePluginLog = false;
	private boolean concurrentQuestsProgression = true;
	private long cameraModeRefreshTicks = 5L;
	private boolean cameraModeLockView = false;
	private List<BukkitTask> tasks = new ArrayList<BukkitTask>();
	private int maxConcurrentQuestsPerPlayer = 1;
	private Set<Integer> timeLimitReminderTimes = new HashSet<Integer>();
	private boolean deluxeChatHideChat, deluxeChatHideChatJson, deluxeChatHidePrivateMessage;

	// get
	/**
	 * @return the quest model manager
	 */
	public ModuleManager getModuleManager() {
		return modelManager;
	}

	/**
	 * @return the quest manager
	 */
	public QuestManager getQuestManager() {
		return questManager;
	}

	/**
	 * @return the quest journal utils
	 */
	public JournalUtils getJournalUtils() {
		return journalUtils;
	}

	/**
	 * @return if concurrent quests progression should be allowed for the same event
	 */
	public boolean getConcurrentQuestsProgression() {
		return concurrentQuestsProgression;
	}

	/**
	 * @return if the camera mode should lock the player's view as well
	 */
	public boolean getCameraModeLockView() {
		return cameraModeLockView;
	}

	/**
	 * @return the max concurrent quests amount per player
	 */
	public int getMaxConcurrentQuestsPerPlayer() {
		return maxConcurrentQuestsPerPlayer;
	}

	/**
	 * @return the times (in seconds) where we should eventually remind the player of the time limits
	 */
	public Set<Integer> getTimeLimitReminderTimes() {
		return timeLimitReminderTimes;
	}

	public boolean isDeluxeChatHideChat() {
		return deluxeChatHideChat;
	}

	public boolean isDeluxeChatHideChatJson() {
		return deluxeChatHideChatJson;
	}

	public boolean isDeluxeChatHidePrivateMessage() {
		return deluxeChatHidePrivateMessage;
	}

	// methods
	private File logFile = null;
	private SimpleDateFormat logFileDateFormat = new SimpleDateFormat("HH':'mm':'ss");
	private List<String> toLog = new ArrayList<String>();

	public void pluginLog(Quest quest, String forIndividual, String branchId, String objectId, String poolId, String message) {
		// not enabled
		if (!pluginLog) {
			return;
		}
		try {
			// build line
			String line = "";
			if (quest != null) {
				int coop = quest.getCoopUsers().size();
				line += "{QUEST " + quest.getModelId() + "} {LEADER " + quest.getLeader().toOfflinePlayer().getName() + "} " + (coop > 0 ? " {COOP " + coop + "} " : "");
			}
			line += message + " ";
			if (branchId != null) line += "{BRANCH " + branchId + "} ";
			if (forIndividual != null && !forIndividual.isEmpty()) line += "{" + forIndividual + "} ";
			if (objectId != null) line += "{OBJECT " + objectId + "} ";
			if (poolId != null) line += "{POOL " + poolId + "} ";
			// add line with timestamp in file
			toLog.add("[" + logFileDateFormat.format(GCore.inst().getCalendarInstance().getTime()) + "] " + line);
			// log in console
			if (consolePluginLog) {
				debug(line);
			}
		} catch (Exception exception) {
			exception.printStackTrace();
			error("Couldn't log '" + message + "'");
		}
	}

	public void savePluginLog() {
		if (toLog.isEmpty()) return;
		try {
			// create file
			if (logFile == null) {
				logFile = new File(getDataFolder() + "/plugin_log.log");
			}
			if (!logFile.getParentFile().exists()) {
				logFile.getParentFile().mkdirs();
			}
			if (!logFile.exists()) {
				logFile.createNewFile();
			}
			// write lines
			BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true));
			for (String line : toLog) {
				writer.write(line + "\n");
			}
			writer.close();
			// clear logs
			toLog.clear();
		} catch (Throwable ignored) {
		}
	}

	// ------------------------------------------------------------
	// Data and configuration
	// ------------------------------------------------------------

	private QCDataManager dataManager = null;
	private YMLConfiguration configuration = null;
	private Map<String, String> globalVariables = new HashMap<String, String>();

	@Override
	public YMLConfiguration getConfiguration() {
		return configuration;
	}

	public Map<String, String> getGlobalVariables() {
		return globalVariables;
	}

	public String getGlobalVariable(String name) {
		name = name.toLowerCase();
		return globalVariables.containsKey(name) ? globalVariables.get(name) : "{unknown_global_variable:" + name + "}";
	}

	public QCDataManager getData() {
		return dataManager;
	}

	public File getQuestModelsFolder() {
		return new File(getDataFolder() + "/quests/models/");
	}

	public File getGuisFolder() {
		return new File(getDataFolder() + "/guis/");
	}

	@Override
	protected void unregisterData() {
		dataManager.disable();
	}

	@Override
	public void resetData() {
		// remove journals
		for (Player pl : Utils.getOnlinePlayers()) {
			journalUtils.remove(pl);
		}

		// reset data
		dataManager.reset();
	}

	// ------------------------------------------------------------
	// ACTIVATION
	// ------------------------------------------------------------

	@Override
	protected boolean preEnable() {
		// move NPCs file to GCore
		File oldFile = new File(getDataFolder() + "/npcs.yml");
		if (oldFile.exists()) {
			try {
				File newFile = new File(getDataFolder().getParentFile() + "/GCore/npcs.yml");
				if (newFile.exists()) {
					newFile = new File(getDataFolder().getParentFile() + "/GCore/npcs_old_questcreator.yml");
					if (newFile.exists()) {
						newFile = null;
					}
				}
				if (newFile != null) {
					FileUtils.moveFile(oldFile, newFile);
					success("Moved npcs.yml file to the GCore data directory");
				}
			} catch (IOException exception) {
				exception.printStackTrace();
				error("Couldn't move npcs.yml file to the GCore data directory");
			}
		}
		// spigot resource id
		this.spigotResourceId = 38734;
		// success
		return true;
	}

	private boolean isFirstEnable = true;

	@Override
	protected boolean innerReload() {
		// configuration
		if (!isFirstEnable) {
			this.configuration = new YMLConfiguration(this, new File(getDataFolder() + "/config.yml"), "config.yml", false, true);
			success("Loaded config.yml");
		}

		// load locale file
		reloadLocale(QCLocale.file);

		// settings
		pluginLog = getConfiguration().getBoolean("detailed_debug_informations", false);
		consolePluginLog = getConfiguration().getBoolean("console_detailed_debug_informations", false);
		concurrentQuestsProgression = getConfiguration().getBoolean("allow_concurrent_quests_progression", true);
		maxConcurrentQuestsPerPlayer = getConfiguration().getInt("max_active_quests_player", 1);
		cameraModeLockView = getConfiguration().getBoolean("camera_mode_lock_view", false);
		cameraModeRefreshTicks = getConfiguration().getLong("camera_mode_refresh_ticks", 5L);
		timeLimitReminderTimes.clear();
		for (String raw : getConfiguration().getList("time_limit_reminder", Utils.split(",", "1,2,3,4,5,10,15,30,60,180,300,600,900,1800,3000,6000", false))) {
			Integer parsed = Utils.integerOrNull(raw);
			if (parsed != null) {
				timeLimitReminderTimes.add(parsed);
			}
		}
		deluxeChatHideChat = getConfiguration().getBoolean("deluxe_chat_hide_chat", true);
		deluxeChatHideChatJson = getConfiguration().getBoolean("deluxe_chat_hide_chat_json", true);
		deluxeChatHidePrivateMessage = getConfiguration().getBoolean("deluxe_chat_hide_private_message", true);

		// global variables
		YMLConfiguration gvars = new YMLConfiguration(this, new File(getDataFolder() + "/global_variables.yml"), "global_variables.yml", true, true);
		globalVariables.clear();
		for (String gvar : gvars.getKeysForSection("global_variables", false)) {
			globalVariables.put(gvar.toLowerCase(), gvars.getString("global_variables." + gvar, null));
		}

		// models and dynmap markers
		modelManager.reloadConfig();
		if (integrationDynmap != null) {
			integrationDynmap.reloadMarkers();
		}

		// notify model loading errors
		new BukkitRunnable() {
			@Override
			public void run() {
				for (Player pl : Utils.getOnlinePlayers()) {
					if (QCPerm.QUESTCREATOR_COMMAND_EDIT.has(pl) || QCPerm.QUESTCREATOR_ADMIN.has(pl)) {
						QuestCreator.inst().getModuleManager().notifyLoadingErrors(pl);
					}
				}
			}
		}.runTaskLater(QuestCreator.inst(), 20L);

		// journal utils
		journalUtils = new JournalUtils();

		// camera mode task
		for (BukkitTask task : tasks) {
			if (task instanceof CameraModeTask) {
				task.cancel();
			}
		}
		tasks.add(new CameraModeTask().runTaskTimer(this, 100L, cameraModeRefreshTicks));

		// data manager
		if (dataManager == null) {
			BackEnd backend = getConfiguration().getEnumValue("data.backend", BackEnd.class, BackEnd.JSON);
			if (backend == null) {
				backend = BackEnd.JSON;
			}
			this.dataManager = new QCDataManager(backend);
			dataManager.enable();
		}

		// success
		return true;
	}

	// ----------------------------------------------------------------------
	// Enable
	// ----------------------------------------------------------------------

	@Override
	protected boolean enable() {
		// configuration
		this.configuration = new YMLConfiguration(this, new File(getDataFolder() + "/config.yml"), "config.yml", false, true);
		success("Loaded config.yml");

		// write default files
		File questsFolder = new File(getDataFolder() + "/quests/");
		if (!questsFolder.exists()) questsFolder.mkdirs();
		ResourceExtractor extractor = new ResourceExtractor(QuestCreator.inst(), questsFolder, "quests", null);
		try {
			extractor.extract(false, false);
		} catch (IOException exception) {
			exception.printStackTrace();
			error("Could not extract the default quest files");
		}

		File questsModelsFolder = new File(getDataFolder() + "/quests/models/");
		if (!questsModelsFolder.exists()) questsModelsFolder.mkdirs();
		if (getConfiguration().getBoolean("generate_example_quests", true)) {
			extractor = new ResourceExtractor(QuestCreator.inst(), questsModelsFolder, "quests/models", null);
			try {
				extractor.extract(false, true);
			} catch (IOException exception) {
				exception.printStackTrace();
				error("Could not extract the default quest models files");
			}
		}

		File guisFolder = new File(getDataFolder() + "/guis/");
		if (!guisFolder.exists()) guisFolder.mkdirs();
		extractor = new ResourceExtractor(QuestCreator.inst(), guisFolder, "guis", null);
		try {
			extractor.extract(false, true);
		} catch (IOException exception) {
			exception.printStackTrace();
			error("Could not extract the default guis files");
		}

		// managers that don't change on reload
		modelManager = new ModuleManager();
		questManager = new QuestManager();

		// activate
		if (getConfiguration().getBoolean("delay_quest_load", false)) {
			log("Plugin will keep loading in five seconds (quest load delay is enabled in config)");
			new BukkitRunnable() {
				@Override
				public void run() {
					delayedActivation();
				}
			}.runTaskLater(this, 100L);
		} else {
			delayedActivation();
		}

		// return
		return true;
	}

	private void delayedActivation() {
		// register placeholders parsers
		PlaceholderParser.register("questcreator_variables", new SimplePlaceholderParser(100, '{', '}', Utils.asList("§7QC variables : §8{variable:VARIABLE}")) {
			@Override
			protected String parsePlaceholders(Player player, String placeholderContent) {
				if (player != null) {
					if (placeholderContent.toLowerCase().startsWith("variable:")) {
						if (dataManager != null && dataManager.getUsers() != null) {
							QCUser user = dataManager.getUsers().getElement(player);
							if (user != null) {
								return user.getVariable(placeholderContent.substring("variable:".length()));
							}
						}
					} else if (placeholderContent.toLowerCase().equals("questcreator_player_location")) {
						return Utils.serializeWXYZLocation(player.getLocation());
					}
				}
				return null;
			}
		});
		PlaceholderParser.register("questcreator_globalvariables", new SimplePlaceholderParser(150, '{', '}', Utils.asList("§7QC global variables : §8{gvariable:VARIABLE}")) {
			@Override
			protected String parsePlaceholders(Player player, String placeholderContent) {
				if (placeholderContent.toLowerCase().startsWith("gvariable:")) {
					return getGlobalVariable(placeholderContent.substring("gvariable:".length()));
				}
				return null;
			}
		});

		// initialize integration
		initializeIntegration();

		// inner reload
		innerReload();
		isFirstEnable = false;

		// tasks
		debug("Starting tasks soon");
		tasks.addAll(Utils.asList(
				new ActionbarUpdateTask().runTaskTimer(this, 100L, 40L),// update actionbar every 2 seconds
				new CitizensGoalsCleanupTask().runTaskTimer(this, 100L, 20L),// cleanup npc goals every second
				(ServerVersion.IS_1_14 ? new ParticlesUpdateTask114().runTaskTimer(this, 100L, 20L)
						: new ParticlesUpdateTask().runTaskTimerAsynchronously(this, 100L, 20L)),// update particles every second
				new PoolsStartTask().runTaskTimer(this, 100L, 20L * 60L),// auto start pools every minute
				new QuestQueuesStartTask().runTaskTimer(this, 100L, 20L * 60L),// update quest queues every minute
				new QuestsCancelTask().runTaskTimer(this, 100L, 20L * 60L),// cancel inactive quests every minute
				new QuestsStartTask().runTaskTimer(this, 100L, 20L * 60L),// auto start quests every minute
				new QuestTimerUpdateTask().runTaskTimer(this, 100L, 20L),// update quests with timer every second
				new BukkitRunnable() {
					@Override
					public void run() {
						savePluginLog();
					}
				}.runTaskTimer(this, 20L, 20L),
				new BukkitRunnable() {
					@Override
					public void run() {
						saveNeededData(true);
					}
				}.runTaskTimerAsynchronously(this, 20L * 30L, 20L * 30L)
				));

		// events
		Bukkit.getPluginManager().registerEvents(new BlockEvents(), this);
		Bukkit.getPluginManager().registerEvents(blockBreakRegularListeners, this);
		Bukkit.getPluginManager().registerEvents(new EntityEvents(), this);
		Bukkit.getPluginManager().registerEvents(new ItemEvents(), this);
		Bukkit.getPluginManager().registerEvents(new NpcEvents(), this);
		Bukkit.getPluginManager().registerEvents(new PlayerEvents(), this);
		Bukkit.getPluginManager().registerEvents(new ProjectileEvents(), this);
		Bukkit.getPluginManager().registerEvents(new QuestEvents(), this);
		Bukkit.getPluginManager().registerEvents(new VehicleEvents(), this);

		if (ServerVersion.CURRENT.isAtLeast(ServerVersion.MC_1_9_4)) {
			Bukkit.getPluginManager().registerEvents(new Events_1_9_4(), this);
		}
		if (ServerVersion.CURRENT.isLessThan(ServerVersion.MC_1_12)) {
			Bukkit.getPluginManager().registerEvents(new Events_pre_1_12(), this);
		}

		// commands
		CommandRoot root = new ArgRoot();
		registerCommand(root, QCPerm.QUESTCREATOR_ADMIN);
		root.addChild(new ArgSystem());
		root.addChild(new ArgEdit());
		root.addChild(new ArgVariable());
		root.addChild(new ArgSetcompleted());
		root.addChild(new ArgReset());
		root.addChild(new ArgResetnpcs());
		root.addChild(new ArgResetpool());
		root.addChild(new ArgGoto());
		root.addChild(new ArgList());
		root.addChild(new ArgStart());
		root.addChild(new ArgInvite());
		root.addChild(new ArgQueue());
		root.addChild(new ArgStop());
		root.addChild(new ArgStats());
		root.addChild(new ArgMenu());
		root.addChild(new ArgRanking());
		root.addChild(new ArgProgress());
		root.addChild(new ArgScoreboard());
		root.addChild(new ArgActionbar());
		root.addChild(new ArgBossbar());
		root.addChild(new ArgJournal());

		// export object and condition list
		try {
			DescUtils.describe(DescType.OBJECT_LIST, false, Bukkit.getConsoleSender());
			DescUtils.describe(DescType.CONDITION_LIST, false, Bukkit.getConsoleSender());
		} catch (Throwable exception) {
			error("Couldn't save object/condition list");
		}
	}

	// ----------------------------------------------------------------------
	// Disable
	// ----------------------------------------------------------------------

	@Override
	protected void disable() {
		// Unregister placeholder parsers
		PlaceholderParser.unregister("questcreator_globalvariables");
		PlaceholderParser.unregister("questcreator_variables");
		// Cancel tasks
		for (BukkitTask task : tasks) {
			task.cancel();
		}
		tasks.clear();
		// cleanup npc goals
		if (integrationCitizens != null) {
			integrationCitizens.cleanupNpcGoals(true);
		}
		// remove journals
		if (journalUtils != null) {
			for (Player player : Utils.getOnlinePlayers()) {
				journalUtils.remove(player);
			}
		}
		// remove scoreboards
		for (Player player : Utils.getOnlinePlayers()) {
			questManager.removeScoreboard(player);
		}
		// pause and save quests
		if (questManager != null) {
			List<Quest> toSave = new ArrayList<Quest>(), toDelete = new ArrayList<Quest>();
			for (Quest quest : getData().getQuests().getAll().values()) {
				PauseResult result = quest.pauseQuest();
				if (result.equals(PauseResult.MUST_SAVE)) {
					toSave.add(quest);
				} else if (result.equals(PauseResult.MUST_DELETE)) {
					toDelete.add(quest);
				}
			}
			getData().getQuests().push(false, toSave);
			getData().getQuests().delete(false, toDelete);
		}
		// save data
		saveNeededData(false);
	}

	// ----------------------------------------------------------------------
	// data
	// ----------------------------------------------------------------------

	public void saveNeededData(boolean withQuests) {
		// save disk board
		dataManager.getBoard().saveIfNeeded();
		// save quests
		if (withQuests) {
			dataManager.getQuests().pushAsync(Utils.asList(dataManager.getQuests().getAll().values()));// push them all because in the push method of Quest we check if it must be saved
		}
	}

}
