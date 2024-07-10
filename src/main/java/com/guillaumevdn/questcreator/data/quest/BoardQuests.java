package com.guillaumevdn.questcreator.data.quest;

import java.io.File;
import java.io.FileReader;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.event.Listener;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyed;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyedJson;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyedSQL;
import com.guillaumevdn.gcore.lib.data.board.keyed.KeyedBoardRemote;
import com.guillaumevdn.gcore.lib.data.sql.MySQLHandler;
import com.guillaumevdn.gcore.lib.data.sql.Query;
import com.guillaumevdn.gcore.lib.data.sql.SQLHandler;
import com.guillaumevdn.gcore.lib.data.sql.SQLiteHandler;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.reflection.Reflection;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.data.user.BoardUsersQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.model.ModelSaving;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public class BoardQuests extends KeyedBoardRemote<UUID, Quest> implements Listener {

	private static BoardQuests instance = null;

	public static BoardQuests inst() {
		return instance;
	}

	public BoardQuests() {
		super(QuestCreator.inst(), "questcreator_quests_v6", Quest.class, 20);
		instance = this;
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- get
	// ----------------------------------------------------------------------------------------------------

	public List<Quest> getCacheValuesWithModel(String modelId) {
		return streamResultValues(s -> s.filter(q -> q.getModelId().equalsIgnoreCase(modelId)).collect(Collectors.toList()));
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- data
	// ----------------------------------------------------------------------------------------------------

	private RWHashMap<UUID, DiscardReason> discardReasons = new RWHashMap<>(0, 1f);
	private RWHashSet<UUID> processingUserWithQuests = new RWHashSet<>(0);

	public DiscardReason getDiscardReason(UUID questUUID) {
		return discardReasons.get(questUUID);
	}

	public void markAsProcessingWithQuests(UUID userUUID, boolean mark) {
		if (mark) {
			processingUserWithQuests.add(userUUID);
		} else {
			processingUserWithQuests.remove(userUUID);
		}
	}

	public final void putInCache(Quest quest) {
		putInCache(quest.getUniqueId(), quest);
	}

	@Override
	protected void pulledElement(BukkitThread thread, UUID reference, Quest quest) {
		// quest was discarded for some reason
		if (quest == null) {
			discardReasons.put(reference, DiscardReason.DISCARDED_BY_BOARD);
			return;
		}

		// log
		LogUtils.log(LogType.QUEST_FETCHED, quest);

		// validate model
		ElementModel model = ConfigQC.models.getElement(quest.getModelId()).orNull();
		if (model == null) {
			// if we're running bungeecord and should skip unknown models, just discard
			if (QuestCreator.inst().getBungeeHandler() != null && ConfigQC.bungeecordSkipUnknownModels) {
				discardReasons.put(reference, DiscardReason.BUNGEE_IGNORE_INVALID_MODEL);
				removeElementsFromCache(CollectionUtils.asSet(reference));
				return;
			}
			// force validate model by getting it ; this will remove the quest from valuesCache, and also from the users' quests
			// list !
			discardReasons.put(reference, DiscardReason.INVALID_MODEL);
			try {
				quest.getModel();
			} catch (Throwable ignored) {
				QuestCreator.inst().getMainLogger().error(ignored.getMessage());
			}
			return;
		}

		// discard quest if leader isn't online and coop players can't progress the quest when he's offline
		// - ignore the case where we're using UserQC.processWithQuests, load it normally
		if (quest.getModel().getDisposeOnLeaderDisconnect().parse(quest).orElse(true) && quest.getOnlineLeader() == null
				&& !processingUserWithQuests.contains(quest.getLeader())) {
			discardReasons.put(reference, DiscardReason.LEADER_OFFLINE);
			removeElementsFromCache(CollectionUtils.asSet(reference));
			return;
		}

		// quest was loaded but the leader isn't connected here (means a coop player loaded it on this server)
		// make sure that there's not actually another instance of the quest somewhere else (either leader or another coop
		// player) and prevent saving until we're sure
		// - ignore the case where we're using UserQC.processWithQuests, load it normally
		if (quest.getOnlineLeader() == null && !processingUserWithQuests.contains(quest.getLeader())) {
			BungeeHandler.ifPresentDo(bungee -> {
				bungee.awaitCoopQuestConfirmation.add(quest.getUniqueId());
				bungee.sendForward(bungee.CHANNEL_CAN_LOAD_COOP_QUEST, (writer, log) -> {
					writer.writeLong(quest.getUniqueId().getMostSignificantBits());
					writer.writeLong(quest.getUniqueId().getLeastSignificantBits());
					log.add(quest.getUniqueId().toString());
				});
				// if nobody denied this after 15s, allow saving
				QuestCreator.inst().operateAsyncLater(() -> bungee.awaitCoopQuestConfirmation.remove(quest.getUniqueId()), null, 15 * 20);
			});
			// still allow quest to be resumed anyway
		}

		// synchronize entities (for old local boards that didn't have the map yet)
		quest.getLinkedMobs().forEach(ent -> BoardLocalQC.inst().setLinkedQuestEntity(ent.getUniqueId(), quest.getUniqueId()));

		// resume quest if paused
		// - UNLESS we're using UserQC.processWithQuests when the player is offline
		if (!processingUserWithQuests.contains(quest.getLeader())) {
			QuestUtilsFlow.resumeQuest(quest);
		}
	}

	@Override
	protected void beforeDisposeCacheElement(BukkitThread thread, UUID reference, Quest quest) {
		if (quest != null) {
			// pause quests
			QuestUtilsFlow.pauseQuest(quest); // this will add quest to "save later" and it'll be saved on dispose

			// put it in our current worker if saving is PLUGIN_ENABLED
			if (quest.getModel().getSaving().parseGeneric().orElse(ModelSaving.ENABLED).equals(ModelSaving.PLUGIN_ACTIVE)) {
				if (WorkerQC.inst() != null) { // null if plugin is disabling, in which case we don't care
					WorkerQC.inst().setAwaitingPluginActiveSavingQuests(quest.getLeader(), quest);
				}
			}
		}
	}

	@Override
	protected void beforePushElements(BukkitThread thread, Set<UUID> references) {
		CollectionUtils.iterate(references, (next, it) -> {
			Quest quest = getCachedValue(next);
			if (quest == null || !ModelSaving.ENABLED.equals(quest.getModel().getSaving().parse(quest).orElse(ModelSaving.ENABLED))) {
				it.remove();
			} else {
				LogUtils.log(LogType.QUEST_PUSHING, quest);
			}
		});
	}

	// ----------------------------------------------------------------------------------------------------
	// connectors
	// ----------------------------------------------------------------------------------------------------

	@Override
	protected ConnectorKeyed<UUID, Quest> createConnectorJson() {
		return new ConnectorKeyedJson<UUID, Quest>(this) {

			@Override
			public File getRoot() {
				return QuestCreator.inst().getDataFile("data_v6/quests/");
			}

			@Override
			public File getFile(UUID key) {
				return QuestCreator.inst().getDataFile("data_v6/quests/" + key + ".json");
			}

			@Override
			public UUID getKey(File file) {
				return ObjectUtils.uuidOrNull(FileUtils.getSimpleName(file));
			}

			@Override
			protected Quest valueFromJson(FileReader reader) {
				try {
					return super.valueFromJson(reader);
				} catch (Throwable error) {
					if (Reflection.stackTraceContainsIgnoreCase(error, "QuestError")) {
						// discarded by fast fail ; ignore, it will be stopped and removed from board
						return null;
					}
					throw error;
				}
			}

		};
	}

	private ConnectorKeyedSQL<UUID, Quest> createConnectorSQL(SQLHandler handler) {
		return new ConnectorKeyedSQL<UUID, Quest>(this, handler) {

			@Override
			public String keyName() {
				return "quest_uuid";
			}

			@Override
			protected UUID decodeKey(String raw) {
				return UUID.fromString(raw); // row can't contain an invalid UUID, since the query was built from a valid UUID object
			}

			@Override
			protected Quest decodeValue(String jsonData) {
				return QuestCreator.inst().getGson().fromJson(jsonData, Quest.class);
			}

			@Override
			protected String encodeValue(Quest value) {
				return QuestCreator.inst().getGson().toJson(value);
			}

			@Override
			protected void logPulled(UUID key, Quest value, String rawKey, String rawValue) {
				getLogger().info("Read quest :\n" + rawKey + "\n" + rawValue);
			}

			@Override
			protected void logPullQuery(Set<UUID> references, Query query) {
				for (UUID reference : references) {
					final UserQC user = BoardUsersQC.inst()
							.streamResultValues(str -> str.filter(u -> u.getActiveQuests().containsValue(reference)).findAny().orElse(null));
					if (user != null)
						LogUtils.log(LogType.QUEST_QUERY_FETCH, reference, Bukkit.getOfflinePlayer(user.getUniqueId()),
								query.logToString(reference.toString()));
				}
			}

			@Override
			protected void logPush(Collection<? extends UUID> references, Query query) {
				for (UUID reference : references) {
					final Quest quest = getCachedValue(reference);
					if (quest != null)
						LogUtils.log(LogType.QUEST_QUERY_PUSH, reference, quest, quest.getOfflineLeader(), query.logToString(reference.toString()));
					else {
						final UserQC user = BoardUsersQC.inst()
								.streamResultValues(str -> str.filter(u -> u.getActiveQuests().containsValue(reference)).findAny().orElse(null));
						if (user != null)
							LogUtils.log(LogType.QUEST_QUERY_PUSH, reference, Bukkit.getOfflinePlayer(user.getUniqueId()),
									query.logToString(reference.toString()));
					}
				}
			}

		};
	}

	@Override
	protected ConnectorKeyed<UUID, Quest> createConnectorMySQL() {
		return createConnectorSQL(new MySQLHandler(ConfigGCore.createMySQLConnector(getPlugin())));
	}

	@Override
	protected ConnectorKeyed<UUID, Quest> createConnectorSQLite() {
		return createConnectorSQL(new SQLiteHandler(getPlugin(), QuestCreator.inst().getDataFile("data_v6/quests.sqlite.db")));
	}

}
