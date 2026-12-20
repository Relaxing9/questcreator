package com.guillaumevdn.questcreator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.collection.LowerCaseHashMap;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.data.DataBackEnd;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.logging.Logger;
import com.guillaumevdn.gcore.lib.plugin.PluginUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.TextFile;
import com.guillaumevdn.gcore.lib.string.placeholder.PlaceholderReplacer;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Triple;
import com.guillaumevdn.gcore.libs.com.google.gson.GsonBuilder;
import com.guillaumevdn.questcreator.command.QuestcreatorActionbar;
import com.guillaumevdn.questcreator.command.QuestcreatorBossbar;
import com.guillaumevdn.questcreator.command.QuestcreatorComplete;
import com.guillaumevdn.questcreator.command.QuestcreatorCompletebranch;
import com.guillaumevdn.questcreator.command.QuestcreatorCoop;
import com.guillaumevdn.questcreator.command.QuestcreatorDiverge;
import com.guillaumevdn.questcreator.command.QuestcreatorEdit;
import com.guillaumevdn.questcreator.command.QuestcreatorGPS;
import com.guillaumevdn.questcreator.command.QuestcreatorGoto;
import com.guillaumevdn.questcreator.command.QuestcreatorIncreaseProgress;
import com.guillaumevdn.questcreator.command.QuestcreatorJournal;
import com.guillaumevdn.questcreator.command.QuestcreatorList;
import com.guillaumevdn.questcreator.command.QuestcreatorLogspam;
import com.guillaumevdn.questcreator.command.QuestcreatorMenu;
import com.guillaumevdn.questcreator.command.QuestcreatorModelVariable;
import com.guillaumevdn.questcreator.command.QuestcreatorPerformglobalbranch;
import com.guillaumevdn.questcreator.command.QuestcreatorPerformglobalobject;
import com.guillaumevdn.questcreator.command.QuestcreatorPoints;
import com.guillaumevdn.questcreator.command.QuestcreatorProgress;
import com.guillaumevdn.questcreator.command.QuestcreatorPrompt;
import com.guillaumevdn.questcreator.command.QuestcreatorQueue;
import com.guillaumevdn.questcreator.command.QuestcreatorReset;
import com.guillaumevdn.questcreator.command.QuestcreatorResetpool;
import com.guillaumevdn.questcreator.command.QuestcreatorScoreboard;
import com.guillaumevdn.questcreator.command.QuestcreatorServerVariable;
import com.guillaumevdn.questcreator.command.QuestcreatorSetpooltokens;
import com.guillaumevdn.questcreator.command.QuestcreatorStart;
import com.guillaumevdn.questcreator.command.QuestcreatorState;
import com.guillaumevdn.questcreator.command.QuestcreatorStop;
import com.guillaumevdn.questcreator.command.QuestcreatorTitle;
import com.guillaumevdn.questcreator.command.QuestcreatorUser;
import com.guillaumevdn.questcreator.command.QuestcreatorVariable;
import com.guillaumevdn.questcreator.data.BoardLocalPlayerBlocksQC;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.data.PlayerPlacedBlocksChunk;
import com.guillaumevdn.questcreator.data.furnaces.BoardLocalPlayerFurnacesQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.BoardUsersQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.IntegrationQC;
import com.guillaumevdn.questcreator.integration.advancedmobarena.IntegrationInstanceAdvancedMobArena;
import com.guillaumevdn.questcreator.integration.advancedspawners.IntegrationInstanceAdvancedSpawners;
import com.guillaumevdn.questcreator.integration.autosell.IntegrationInstanceAutoSell;
import com.guillaumevdn.questcreator.integration.boss.IntegrationInstanceBoss;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.integration.citizens.IntegrationInstanceCitizens;
import com.guillaumevdn.questcreator.integration.dreamfish.IntegrationInstanceDreamFish;
import com.guillaumevdn.questcreator.integration.dungeonsxl.IntegrationInstanceDungeonsXL;
import com.guillaumevdn.questcreator.integration.dynmap.IntegrationInstanceDynmap;
import com.guillaumevdn.questcreator.integration.featherboard.IntegrationInstanceFeatherBoard;
import com.guillaumevdn.questcreator.integration.gangsplus.IntegrationInstanceGangsPlus;
import com.guillaumevdn.questcreator.integration.gps.IntegrationInstanceGPS;
import com.guillaumevdn.questcreator.integration.guilds.IntegrationInstanceGuilds;
import com.guillaumevdn.questcreator.integration.heroes.IntegrationInstanceHeroes;
import com.guillaumevdn.questcreator.integration.holographicdisplays.IntegrationInstanceHolographicDisplays;
import com.guillaumevdn.questcreator.integration.jobsreborn.IntegrationInstanceJobsReborn;
import com.guillaumevdn.questcreator.integration.legacy_npc.IntegrationInstanceLegacyNPCs;
import com.guillaumevdn.questcreator.integration.magic.IntegrationInstanceMagic;
import com.guillaumevdn.questcreator.integration.mcmmo.IntegrationInstanceMCMMO;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.IntegrationInstanceMCMMOOverhaul;
import com.guillaumevdn.questcreator.integration.mmocore.IntegrationInstanceMMOCore;
import com.guillaumevdn.questcreator.integration.mmoitems.IntegrationInstanceMMOItems;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.IntegrationInstanceMythicMobsV4;
import com.guillaumevdn.questcreator.integration.mythicmobs.v5.IntegrationInstanceMythicMobsV5;
import com.guillaumevdn.questcreator.integration.nuvotifier.IntegrationInstanceNuVotifier;
import com.guillaumevdn.questcreator.integration.parties.IntegrationInstanceParties;
import com.guillaumevdn.questcreator.integration.phatloots.IntegrationInstancePhatLoots;
import com.guillaumevdn.questcreator.integration.pinataparty.IntegrationInstancePinataParty;
import com.guillaumevdn.questcreator.integration.placeholderapi.IntegrationInstancePlaceholderAPI;
import com.guillaumevdn.questcreator.integration.racesofthana.IntegrationInstanceRacesOfThana;
import com.guillaumevdn.questcreator.integration.shopkeepers.IntegrationInstanceShopkeepers;
import com.guillaumevdn.questcreator.integration.skillapi.IntegrationInstanceSkillAPI;
import com.guillaumevdn.questcreator.integration.superiorskyblock.IntegrationInstanceSuperiorSkyblock2;
import com.guillaumevdn.questcreator.integration.tokenenchant.IntegrationInstanceTokenEnchant;
import com.guillaumevdn.questcreator.integration.votingplugin.IntegrationInstanceVotingPlugin;
import com.guillaumevdn.questcreator.integration.wildstacker.IntegrationInstanceWildStacker;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.branch.BranchTypes;
import com.guillaumevdn.questcreator.lib.condition.ConditionTypes;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;
import com.guillaumevdn.questcreator.lib.gui.element.item.type.GUIItemTypesQC;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;
import com.guillaumevdn.questcreator.lib.queue.QueuedQuest;
import com.guillaumevdn.questcreator.lib.scoreboard.ScoreboardMode;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;
import com.guillaumevdn.questcreator.lib.serialization.adapter.AdapterPlayerPlacedBlocksChunk;
import com.guillaumevdn.questcreator.lib.serialization.adapter.AdapterQuest;
import com.guillaumevdn.questcreator.lib.serialization.adapter.AdapterUserQC;
import com.guillaumevdn.questcreator.lib.statistic.StatisticsQC;
import com.guillaumevdn.questcreator.listeners.ChunkEvents;
import com.guillaumevdn.questcreator.listeners.ConnectionEvents;
import com.guillaumevdn.questcreator.listeners.CustomEvents;
import com.guillaumevdn.questcreator.listeners.CustomEvents19;
import com.guillaumevdn.questcreator.listeners.EntityEvents;
import com.guillaumevdn.questcreator.listeners.ItemEvents;
import com.guillaumevdn.questcreator.listeners.PlayerEvents;
import com.guillaumevdn.questcreator.listeners.PlayerEvents18;
import com.guillaumevdn.questcreator.migration.v6_0.config.MigrationV6Config;
import com.guillaumevdn.questcreator.migration.v6_0.data.MigrationV6Data;
import com.guillaumevdn.questcreator.migration.v6_11.MigrationV6_11;
import com.guillaumevdn.questcreator.migration.v6_12.MigrationV6_12;
import com.guillaumevdn.questcreator.migration.v6_14.MigrationV6_14;
import com.guillaumevdn.questcreator.migration.v6_2.MigrationV6_2;
import com.guillaumevdn.questcreator.migration.v6_21.MigrationV6_21;
import com.guillaumevdn.questcreator.migration.v6_24.MigrationV6_24;
import com.guillaumevdn.questcreator.migration.v6_3.MigrationV6_3;
import com.guillaumevdn.questcreator.migration.v6_32.MigrationV6_32;
import com.guillaumevdn.questcreator.migration.v6_4.MigrationV6_4;
import com.guillaumevdn.questcreator.migration.v6_5.MigrationV6_5;
import com.guillaumevdn.questcreator.migration.v6_6.MigrationV6_6;
import com.guillaumevdn.questcreator.migration.v6_7.MigrationV6_7;
import com.guillaumevdn.questcreator.migration.v6_9.MigrationV6_9;
import com.guillaumevdn.questcreator.task.activator.DialogAutoStartTask;
import com.guillaumevdn.questcreator.task.activator.DialogResetTask;
import com.guillaumevdn.questcreator.task.activator.QuestAutoStartTask;
import com.guillaumevdn.questcreator.task.activator.QuestQueueStartTask;
import com.guillaumevdn.questcreator.task.data.InactiveQuestCancelTask;
import com.guillaumevdn.questcreator.task.data.LocalBoardChunksLoadingTask;
import com.guillaumevdn.questcreator.task.data.LocalBoardChunksUnloadingTask;
import com.guillaumevdn.questcreator.task.data.LocalBoardCleanEntitiesTask;
import com.guillaumevdn.questcreator.task.data.OfflinePlayerDataRemovalTask;
import com.guillaumevdn.questcreator.task.data.OfflineUserActionsProcessor;
import com.guillaumevdn.questcreator.task.data.RankingGUIRefresh;
import com.guillaumevdn.questcreator.task.display.HologramsUpdateTask;
import com.guillaumevdn.questcreator.task.display.ParticlesUpdateTask;
import com.guillaumevdn.questcreator.task.display.ProgressNotifyLoopActionbarTask;
import com.guillaumevdn.questcreator.task.display.ProgressNotifyLoopBossbarTask;
import com.guillaumevdn.questcreator.task.display.ProgressNotifyLoopTitleTask;
import com.guillaumevdn.questcreator.task.event.InventoryChangedTask;
import com.guillaumevdn.questcreator.task.quest.CameraModeTask;
import com.guillaumevdn.questcreator.task.quest.GPSUpdateTask;
import com.guillaumevdn.questcreator.task.quest.PoolsProcessTask;
import com.guillaumevdn.questcreator.task.quest.QuestTimerTask;

/**
 * @author GuillaumeVDN
 */
public final class QuestCreator extends GPlugin<ConfigQC, PermissionQC> {

    private static QuestCreator instance;

    public static QuestCreator inst() {
        return instance;
    }

    public QuestCreator() {
        super(38734, "questcreator", "qc", ConfigQC.class, PermissionQC.class, "data_v6", MigrationV6Config.class, MigrationV6Data.class, MigrationV6_2.class,
                MigrationV6_3.class, MigrationV6_4.class, MigrationV6_5.class, MigrationV6_6.class, MigrationV6_7.class, MigrationV6_9.class,
                MigrationV6_11.class, MigrationV6_12.class, MigrationV6_14.class, MigrationV6_21.class, MigrationV6_24.class, MigrationV6_32.class);
        instance = this;
    }

    @Override
    protected void preEnable() throws Throwable {
        // maybe create migration data files
        MigrationV6Config migration = new MigrationV6Config();
        if (!migration.wasMade() && !migration.mustMigrate()) {
            migration.markMade();
            new MigrationV6Data().markMade();
        }
    }

    @Override
    public GsonBuilder createGsonBuilder() {
        return super.createGsonBuilder().registerTypeAdapter(Quest.class, AdapterQuest.INSTANCE.getGsonAdapter())
                .registerTypeAdapter(UserQC.class, AdapterUserQC.INSTANCE.getGsonAdapter())
                .registerTypeAdapter(PlayerPlacedBlocksChunk.class, AdapterPlayerPlacedBlocksChunk.INSTANCE.getGsonAdapter());
    }

    // ----- base
    private ConditionTypes conditionTypes = null;
    private QuestObjectTypes questObjectTypes = null;
    private BranchTypes branchTypes = null;
    private ActivatorTypes activatorTypes = null;
    private EventRegistry eventRegistry = null;

    private WorkerQC worker = null;
    private BungeeHandler bungeeHandler = null;
    private Logger questsLogger = null;
    private Logger logSpamLogger = null;
    private Logger bungeeLogger = null;
    private List<String> disabledIntegrations = new ArrayList<>();

    private transient Map<String, List<Triple<Party, QuestStartCause, Integer>>> reloadingQueue = null;

    public ConditionTypes getConditionTypes() {
        return conditionTypes;
    }

    public QuestObjectTypes getQuestObjectTypes() {
        return questObjectTypes;
    }

    public BranchTypes getBranchTypes() {
        return branchTypes;
    }

    public ActivatorTypes getActivatorTypes() {
        return activatorTypes;
    }

    public WorkerQC getWorker() {
        return worker;
    }

    public BungeeHandler getBungeeHandler() {
        return bungeeHandler;
    }

    public Logger getQuestsLogger() {
        return questsLogger;
    }

    public Logger getBungeeLogger() {
        return bungeeLogger;
    }

    public Logger getLogSpamLogger() {
        return logSpamLogger;
    }

    public List<String> getDisabledIntegrations() {
        return disabledIntegrations;
    }

    // ----- plugin
    @Override
    protected void registerTypes() {
        SerializerQC.init();
        eventRegistry = new EventRegistry(); // initialize events before objects because they're needed
        GUIItemTypesQC.init();
        conditionTypes = new ConditionTypes();
        questObjectTypes = new QuestObjectTypes();
        questObjectTypes.values().stream().filter(type -> type instanceof QuestObjectTypeEvent).forEach(type -> {
            ((QuestObjectTypeEvent) type).getEvent().registerListener();
        });
        branchTypes = new BranchTypes();
        activatorTypes = new ActivatorTypes();
    }

    @Override
    protected void registerTexts() {
        registerTextFile(new TextFile<>(QuestCreator.inst(), "questcreator.yml", TextQC.class));
        registerTextFile(new TextFile<>(QuestCreator.inst(), "questcreator_editor.yml", TextEditorQC.class));
    }

    private static final Map<String, Class<? extends IntegrationInstanceQC>> INTEGRATIONS = CollectionUtils.asUnmodifiableMap("AdvancedMobArena",
            IntegrationInstanceAdvancedMobArena.class, "AdvancedSpawners", IntegrationInstanceAdvancedSpawners.class, "AutoSell",
            IntegrationInstanceAutoSell.class, "Boss", IntegrationInstanceBoss.class, "Citizens", IntegrationInstanceCitizens.class, "DreamFish",
            IntegrationInstanceDreamFish.class, "DungeonsXL", IntegrationInstanceDungeonsXL.class, "dynmap", IntegrationInstanceDynmap.class, "FeatherBoard",
            IntegrationInstanceFeatherBoard.class, "GangsPlus", IntegrationInstanceGangsPlus.class, "GPS", IntegrationInstanceGPS.class, "Guilds",
            IntegrationInstanceGuilds.class, "Heroes", IntegrationInstanceHeroes.class, "HolographicDisplays", IntegrationInstanceHolographicDisplays.class,
            "Jobs", IntegrationInstanceJobsReborn.class, "Magic", IntegrationInstanceMagic.class, "MMOCore", IntegrationInstanceMMOCore.class, "MMOItems",
            IntegrationInstanceMMOItems.class, "Votifier", IntegrationInstanceNuVotifier.class, "Parties", IntegrationInstanceParties.class, "PhatLoots",
            IntegrationInstancePhatLoots.class, "PinataParty", IntegrationInstancePinataParty.class, "PlaceholderAPI", IntegrationInstancePlaceholderAPI.class,
            // "QuantumRPG", IntegrationInstanceQuantumRPG.class,
            "RacesOfThana", IntegrationInstanceRacesOfThana.class, "Shopkeepers", IntegrationInstanceShopkeepers.class, "SkillAPI",
            IntegrationInstanceSkillAPI.class, "SuperiorSkyblock2", IntegrationInstanceSuperiorSkyblock2.class, "TokenEnchant",
            IntegrationInstanceTokenEnchant.class, "VotingPlugin", IntegrationInstanceVotingPlugin.class, "WildStacker", IntegrationInstanceWildStacker.class);

    @Override
    protected void registerAndEnableIntegrations() {
        YMLConfiguration config = QuestCreator.inst().loadConfigurationFile("config.yml");
        disabledIntegrations = config.readStringList("disabled_integrations", new ArrayList<>());

        getMainLogger().info("Registering integrations");

        INTEGRATIONS.forEach((plugin, instanceClass) -> {
            registerAndEnableIntegration(new IntegrationQC<>(plugin, instanceClass));
        });

        try {
            Class.forName("com.gmail.nossr50.datatypes.skills.PrimarySkillType"); // new class
            QuestCreator.inst().registerAndEnableIntegration(new IntegrationQC<>("mcMMO", IntegrationInstanceMCMMOOverhaul.class));
        } catch (Throwable ignored) {
            QuestCreator.inst().registerAndEnableIntegration(new IntegrationQC<>("mcMMO", IntegrationInstanceMCMMO.class));
        }

        Plugin mm = PluginUtils.getPlugin("MythicMobs");
        if (mm != null) {
            int current = StringUtils.getUniqueVersionNumber(mm.getDescription().getVersion().split("-")[0]);
            boolean v5 = current >= StringUtils.getUniqueVersionNumber("5.0.0");
            if (v5) {
                registerAndEnableIntegration(new Integration<>(this, "MythicMobs", IntegrationInstanceMythicMobsV5.class));
            } else {
                registerAndEnableIntegration(new Integration<>(this, "MythicMobs", IntegrationInstanceMythicMobsV4.class));
            }
        }

        if (Version.ATLEAST_1_9 && PluginUtils.isPluginEnabled("ProtocolLib") && NPCManager.inst() != null) {
            registerAndEnableIntegration(new IntegrationQC<>("ProtocolLib", IntegrationInstanceLegacyNPCs.class));
        }
    }

    @Override
    protected Subcommand buildMainCommandBase() {
        return new Subcommand(true, PermissionQC.inst().questcreatorCommandDirectmenu, TextQC.commandDescriptionQuestcreator, CollectionUtils.asList("base")) {

            @Override
            public void perform(CommandCall call) {
                ElementGUIQC gui = ConfigQC.guis.getElement(ConfigQC.mainGUI).orNull();
                if (gui != null) {
                    Player player = call.getSenderPlayer();
                    gui.build(Replacer.of(player)).openFor(player, null);
                } else {
                    getMainCommand().showHelp(call.getSender());
                }
            }

        };
    }

    @Override
    protected void registerData() {
        registerDataBoard(new BoardUsersQC());
        registerDataBoard(new BoardQuests());
        registerDataBoard(new BoardLocalQC());
        registerDataBoard(new BoardLocalPlayerBlocksQC());
        registerDataBoard(new BoardLocalPlayerFurnacesQC());
    }

    @Override
    protected void enable() throws Throwable {
        // working QC
        getMainLogger().info("Initializing worker and caches");
        worker = new WorkerQC(ConfigQC.scoreboardMode, reloadingQueue);
        worker.getScoreboardManager().enable();
        reloadingQueue = null;

        // bungeecord
        if (ConfigQC.bungeecord) {
            if (BoardUsersQC.inst().getBackEnd().equals(DataBackEnd.MYSQL) && BoardQuests.inst().getBackEnd().equals(DataBackEnd.MYSQL)) {
                (bungeeHandler = new BungeeHandler()).activate();
                getMainLogger().info("Enabled BungeeCord handler");
            } else {
                getMainLogger().error("Couldn't enable BungeeCord handler because users and quests board aren't both using SQLConnector");
            }
        }

        // quests logger
        registerLogger(questsLogger = new Logger(this, "quests", ConfigQC.questsLoggerConsole, ConfigQC.questsLoggerFile));
        registerLogger(logSpamLogger = new Logger(this, "logspam", true, false));
        registerLogger(bungeeLogger = new Logger(this, "bungee", ConfigQC.bungeeLoggerConsole, ConfigQC.bungeeLoggerFile));

        // register placeholder containers
        PlaceholderReplacer.register(new PlaceholderReplacer("questcreator_variables", 901, true,
                CollectionUtils.asList("§7QC variables : §8{variable:VARIABLE}"), (placeholderContent, player) -> {
                    if (placeholderContent.toLowerCase().startsWith("variable:")) {
                        UserQC user = UserQC.cachedOrNull(player);
                        return user == null ? null : user.getVariable(placeholderContent.substring("variable:".length()));
                    }
                    return null; // no match
                }));
        PlaceholderReplacer.register(new PlaceholderReplacer("questcreator_servervariables", 902, false,
                CollectionUtils.asList("§7QC server variables : §8{svariable:VARIABLE}"), (placeholderContent, player) -> {
                    if (placeholderContent.toLowerCase().startsWith("svariable:")) {
                        String variable = placeholderContent.substring("svariable:".length());
                        return BoardLocalQC.inst().hasServerVariable(variable) ? BoardLocalQC.inst().getServerVariable(variable)
                                : ConfigQC.unknownGlobalVariableResult;
                    }
                    return null; // no match
                }));
        PlaceholderReplacer.register(new PlaceholderReplacer("questcreator_globalvariables", 903, false,
                CollectionUtils.asList("§7QC global variables : §8{gvariable:VARIABLE}"), (placeholderContent, player) -> {
                    if (placeholderContent.toLowerCase().startsWith("gvariable:")) {
                        return ConfigQC.globalVariables.getOrDefault(placeholderContent.substring("gvariable:".length()), ConfigQC.unknownGlobalVariableResult);
                    }
                    return null; // no match
                }));
        PlaceholderReplacer.register(new PlaceholderReplacer("questcreator_pointscategories", 904, false,
                CollectionUtils.asList("§7QC points categories : §8{pointscategory:CATEGORY_ID}"), (placeholderContent, player) -> {
                    if (placeholderContent.toLowerCase().startsWith("pointscategory:")) {
                        PointsCategory category = ConfigQC.pointsCategories.get(placeholderContent.substring("pointscategory:".length()));
                        return category == null || category.getName() == null ? ConfigQC.unknownGlobalVariableResult : category.getName();
                    }
                    return null; // no match
                }));

        // questcreator command
        // ----- admin
        /* diverge */
        getMainCommand().setSubcommand(new QuestcreatorDiverge());
        /* prompt */
        getMainCommand().setSubcommand(new QuestcreatorPrompt());
        /* edit */
        getMainCommand().setSubcommand(new QuestcreatorEdit());
        /* list */
        getMainCommand().setSubcommand(new QuestcreatorList());
        /* logspam */
        getMainCommand().setSubcommand(new QuestcreatorLogspam());
        /* user */
        getMainCommand().setSubcommand(new QuestcreatorUser());
        /* servervariable */
        getMainCommand().setSubcommand(new QuestcreatorServerVariable());
        /* test */ // getMainCommand().setSubcommand(new Test());

        // ----- user data/manipulation
        /* progress */
        getMainCommand().setSubcommand(new QuestcreatorProgress());
        /* points */
        getMainCommand().setSubcommand(new QuestcreatorPoints());
        /* variable */
        getMainCommand().setSubcommand(new QuestcreatorVariable());
        /* goto */
        getMainCommand().setSubcommand(new QuestcreatorGoto());
        /* complete */
        getMainCommand().setSubcommand(new QuestcreatorComplete());
        /* completebranch */
        getMainCommand().setSubcommand(new QuestcreatorCompletebranch());
        /* reset */
        getMainCommand().setSubcommand(new QuestcreatorReset());
        /* resetpools */
        getMainCommand().setSubcommand(new QuestcreatorResetpool());
        /* setpooltokens */
        getMainCommand().setSubcommand(new QuestcreatorSetpooltokens());
        /* stop */
        getMainCommand().setSubcommand(new QuestcreatorStop());
        /* start */
        getMainCommand().setSubcommand(new QuestcreatorStart());
        /* state */
        getMainCommand().setSubcommand(new QuestcreatorState());
        /* rungbranch */
        getMainCommand().setSubcommand(new QuestcreatorPerformglobalbranch());
        /* rungobject */
        getMainCommand().setSubcommand(new QuestcreatorPerformglobalobject());
        /* modelvariable */
        getMainCommand().setSubcommand(new QuestcreatorModelVariable());
        /* increaseprogress */
        getMainCommand().setSubcommand(new QuestcreatorIncreaseProgress());

        // ----- user settings
        /* actionbar */
        getMainCommand().setSubcommand(new QuestcreatorActionbar());
        /* bossbar */
        getMainCommand().setSubcommand(new QuestcreatorBossbar());
        /* journal */
        getMainCommand().setSubcommand(new QuestcreatorJournal());
        /* scoreboard */
        if (!worker.getScoreboardManager().getMode().equals(ScoreboardMode.NONE))
            getMainCommand().setSubcommand(new QuestcreatorScoreboard());
        /* gps */
        if (getIntegration("GPS").isActivated())
            getMainCommand().setSubcommand(new QuestcreatorGPS());
        /* title */
        getMainCommand().setSubcommand(new QuestcreatorTitle());

        // ----- user action
        /* coop */
        getMainCommand().setSubcommand(new QuestcreatorCoop());
        /* menu */
        getMainCommand().setSubcommand(new QuestcreatorMenu());
        /* queue */
        getMainCommand().setSubcommand(new QuestcreatorQueue());

        // post loading, if elements were loaded already
        if (wereElementsLoaded) {
            postElementsLoading();
        }
    }

    boolean wereElementsLoaded = false;

    public boolean wereElementsLoaded() {
        return wereElementsLoaded;
    }

    void postElementsLoading() { // called from ConfigQC
        try {
            // register dynmap markers now that quests are loaded
            Integration<IntegrationInstanceDynmap> dynmap = getIntegration("dynmap");
            if (dynmap.isActivated()) {
                dynmap.getInstance().createMarkers();
            }

            // register statistics
            getMainLogger().info("Registering statistics");
            StatisticsQC.registerAll();

            // start tasks
            getMainLogger().info("Initializing tasks and listeners");
            registerTask("inventory_changed_task", true, 20, new InventoryChangedTask());
            registerTask("pools_process", true, ConfigQC.poolsProcessTaskTicks, new PoolsProcessTask());
            registerTask("quest_auto_start", true, ConfigQC.questAutoStartTaskTicks, new QuestAutoStartTask());
            registerTask("quest_queue_auto_start", true, ConfigQC.questQueueStartTaskTicks, new QuestQueueStartTask());
            registerTask("quest_timer_async", true, ConfigQC.questTimerAsyncTaskTicks, new QuestTimerTask(ConfigQC.questTimerAsyncTaskTicks));
            registerTask("quest_timer_sync", false, ConfigQC.questTimerSyncTaskTicks, new QuestTimerTask(ConfigQC.questTimerSyncTaskTicks));
            registerTask("camera_mode", false, ConfigQC.cameraModeTaskTicks, new CameraModeTask());
            registerTask("inactive_quest_cancel", true, ConfigQC.inactiveQuestCancelTaskTicks, new InactiveQuestCancelTask());
            registerTask("offline_player_data_removal", true, ConfigQC.offlinePlayerDataRemovalTaskTicks, new OfflinePlayerDataRemovalTask());
            registerTask("particles_update", true, ConfigQC.particlesUpdateTaskTicks, new ParticlesUpdateTask());
            if (getIntegration("HolographicDisplays").isActivated()) {
                registerTask("holograms_update", true, ConfigQC.hologramsRecalculateTicks, new HologramsUpdateTask());
            }
            if (getIntegration("GPS").isActivated()) {
                registerTask("gps_update", true, ConfigQC.gpsUpdateTicks, new GPSUpdateTask());
            }
            registerTask("ranking_gui_refresh", true, ConfigQC.rankingGUIRefreshTicks, new RankingGUIRefresh());
            registerTask("dialog_reset", true, 20, new DialogResetTask());
            registerTask("dialog_auto_start", true, 20, new DialogAutoStartTask());
            registerTask("local_board_chunks_loading", true, 20, new LocalBoardChunksLoadingTask());
            registerTask("local_board_chunks_unloading", true, 20 * 30, new LocalBoardChunksUnloadingTask());
            registerTask("local_board_clean_entities", false /* must be sync to access a chunk's entities ; so bigger delay */, 20 * 60 * 60,
                    new LocalBoardCleanEntitiesTask());
            registerTask("offline_user_actions_processor", true, 5, new OfflineUserActionsProcessor());
            if (ConfigQC.progressNotifyLoopActionbar)
                registerTask("progress_notify_loop_actionbar", false, ConfigQC.progressNotifyActionbarLoopTicks, new ProgressNotifyLoopActionbarTask());
            if (ConfigQC.progressNotifyLoopBossbar)
                registerTask("progress_notify_loop_bossbar", false, ConfigQC.progressNotifyBossbarLoopTicks, new ProgressNotifyLoopBossbarTask());
            if (ConfigQC.progressNotifyLoopTitle)
                registerTask("progress_notify_loop_title", false, ConfigQC.progressNotifyTitleLoopTicks, new ProgressNotifyLoopTitleTask());

            // register listeners
            registerListener("connection", new ConnectionEvents());
            registerListener("entity", new EntityEvents());
            registerListener("item", new ItemEvents());
            registerListener("player", new PlayerEvents());
            if (Version.ATLEAST_1_8) {
                registerListener("player_1.8+", new PlayerEvents18());
            }
            registerListener("custom_events", new CustomEvents());
            registerListener("custom_events_1.9+", new CustomEvents19());
            registerListener("chunk", new ChunkEvents());
            eventRegistry.registerListeners();

        } catch (Throwable exception) {
            failEnable("Couldn't finish post-elements loading", exception);
        }
    }

    @Override
    protected void disable() throws Throwable {
        wereElementsLoaded = false;
        // worker
        if (worker != null) {
            worker.getScoreboardManager().disable();
            // maybe reloading ; save queue
            reloadingQueue = new LowerCaseHashMap(worker.copyQueuedModels().size(), 1f);
            worker.copyQueuedModels().forEach(modelId -> {
                RWArrayList<QueuedQuest> queue = worker.getQuestQueue(modelId);
                reloadingQueue.put(modelId, queue.streamResult(
                        s -> s.map(quest -> Triple.of(quest.getParty(), quest.getStartCause(), quest.getFailCount())).collect(Collectors.toList())));
            });
        }
        // event registry
        if (eventRegistry != null) {
            eventRegistry.unregisterListeners();
            eventRegistry = null;
        }
        // bungee
        if (bungeeHandler != null) {
            bungeeHandler.deactivate();
            bungeeHandler = null;
        }
        // pause quests (board will be saved just after)
        if (BoardQuests.inst() != null) {
            BoardQuests.inst().iterateCache((__, quest) -> QuestUtilsFlow.pauseQuest(quest));
        }
        // unregister placeholder containers
        PlaceholderReplacer.unregister("questcreator_variables");
        PlaceholderReplacer.unregister("questcreator_servervariables");
        PlaceholderReplacer.unregister("questcreator_globalvariables");
    }

}
