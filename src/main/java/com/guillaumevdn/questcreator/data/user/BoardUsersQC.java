package com.guillaumevdn.questcreator.data.user;

import java.io.File;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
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
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.quest.DiscardReason;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.coop.CoopUtils;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalModel;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.journal.JournalUtils;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.pool.PoolUtils;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsProgress;
import com.guillaumevdn.questcreator.lib.queue.QueuedQuest;

/**
 * @author GuillaumeVDN
 */
public class BoardUsersQC extends KeyedBoardRemote<UUID, UserQC> {

	private static BoardUsersQC instance = null;

	public static BoardUsersQC inst() {
		return instance;
	}

	public BoardUsersQC() {
		super(QuestCreator.inst(), "questcreator_users_v6", UserQC.class, 20);
		instance = this;
	}

	private RWHashMap<UUID, PlayerJoinEvent> joinEvents = new RWHashMap<>(0, 1f);

	public void pullElementOrCreate(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		joinEvents.put(player.getUniqueId(), event);
		if (isInitialized()) {
			doPullElementOrCreate(event);
		} else {
			LogUtils.log(LogType.USER_CONNECTED_BOARD_NOT_LOADED, player);
			QuestCreator.inst().registerTask("pull_player_" + player.getName(), true, 10, () -> {
				if (!player.isOnline()) {
					QuestCreator.inst().stopTask("pull_player_" + player.getName());
				} else if (isInitialized()) {
					LogUtils.log(LogType.USER_PULLED_AFTER_BOARD_LOADING, player);
					doPullElementOrCreate(event);
				}
			});
		}
	}

	private void doPullElementOrCreate(PlayerJoinEvent event) {
		Runnable pull = () -> fetchValue(event.getPlayer().getUniqueId(), null, null, false, true);
		if (QuestCreator.inst().getBungeeHandler() == null) {
			pull.run();
		} else {
			QuestCreator.inst().operateAsyncLater(() -> pull.run(), null, ConfigQC.bungeecordDataLoadDelayTicks);
		}
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- data
	// ----------------------------------------------------------------------------------------------------

	@Override
	protected void onInitialized() {
		if (QuestCreator.inst().wereElementsLoaded()) {
			pullOnline();
		}
	}

	public void pullOnline() {
		Set<UUID> keys = PlayerUtils.getOnlineStream().filter(pl -> getCachedValue(pl.getUniqueId()) == null).map(pl -> pl.getUniqueId())
				.collect(Collectors.toSet());
		pullElements(BukkitThread.ASYNC, keys, null);
	}

	@Override
	protected void pulledElement(BukkitThread thread, UUID reference, UserQC usr) {
		// no value ; create it
		if (usr == null) {
			LogUtils.log(LogType.USER_FETCHED, Bukkit.getOfflinePlayer(reference), "no value ; created it");
			putValue(reference, usr = new UserQC(reference), null, true);
		} else {
			LogUtils.log(LogType.USER_FETCHED, Bukkit.getOfflinePlayer(reference), "active quests " + usr.getActiveQuests().toTextString(", ", "="));
		}
		UserQC user = usr; // pepega

		// not connected
		Player player = Bukkit.getPlayer(reference);
		if (player == null) {
			return;
		}

		// valuesCache models
		WorkerQC.inst().cachePlayerModels(player);

		// give journal
		QuestCreator.inst().operateSync(() -> {
			JournalUtils.attemptGive(player);
		});

		// run awaiting end objects
		Replacer replacer = Replacer.justPlayer(player);
		List<Player> plList = CollectionUtils.asList(player);
		user.consumeAwaitingEndObjects().forEach((modelId, endType) -> {
			ElementModel model = ConfigQC.models.getElement(modelId).orNull();
			QuestHistoryElement historyElement = model == null ? null
					: user.getQuestHistory().getLatestElement(model.getId(), CollectionUtils.asList(endType.getA()), endType.getB());
			if (historyElement != null) {
				model.getEndObjects().getElement(endType.getA()).ifPresentDo(objects -> {
					QuestCreator.inst().operateSync(() -> {
						for (QuestObjectNode object : objects.values()) {
							object.getActualValue().attemptToPerformInstantEffects(plList, replacer, model, null, historyElement, endType.getA(), null);
						}
					});
				});
			}
		});

		// run awaiting pool rewards
		user.consumeAwaitingPoolRewards().forEach((poolId, streak) -> {
			ElementPool pool = ConfigQC.pools.getElement(poolId).orNull();
			if (pool != null) {
				QuestCreator.inst().operateSync(() -> {
					pool.getRewards().give(pool, streak, player, replacer);
				});
			}
		});

		// run awaiting group rewards
		user.consumeAwaitingGroupRewards().forEach(poolId -> {
			ElementGroup group = ConfigQC.groups.getElement(poolId).orNull();
			if (group != null) {
				QuestCreator.inst().operateSync(() -> {
					group.getRewards().give(player, replacer);
				});
			}
		});

		// start functional quests
		for (ElementFunctionalModel model : ConfigQC.functionalModels.values()) {
			if (model.getAutoStart().parse(replacer).orElse(true)) {
				int max = model.getMaxCompletions().parse(replacer).orElse(-1);
				if (max <= 0 || user.getFunctionalQuestCompletions(model.getId()) < max) {
					QuestUtilsFlowStart.doStartQuest(player, model);
				}
			}
		}

		// pull quests
		pullQuests(thread, user, null);
	}

	public void pullQuests(BukkitThread thread, UserQC user, Runnable callback) {
		String detailedLog = "";

		// re-add awaiting PLUGIN_ACTIVE saving quests
		List<Quest> awaitingPluginActive = WorkerQC.inst().consumeAwaitingPluginActiveSavingQuests(user.getUniqueId());
		if (awaitingPluginActive != null) {
			awaitingPluginActive.forEach(q -> BoardQuests.inst().putInCache(q));
		}

		// pull quests that aren't already cached (so we don't re-fetch coop quests and lose progress, for example)
		Set<UUID> questsToFetch = user.getActiveQuests()
				.streamResultValues(s -> s.filter(questUUID -> BoardQuests.inst().getCachedValue(questUUID) == null).collect(Collectors.toSet()));

		detailedLog += "\n- user active quests : " + user.getActiveQuests().toTextString(", ", "=");
		detailedLog += "\n- filtered (non-cached) : " + StringUtils.toTextString(", ", questsToFetch.stream().map(k -> k.toString()));
		LogUtils.log(LogType.USER_QUESTS_FETCHING, Bukkit.getOfflinePlayer(user.getUniqueId()), detailedLog);

		Runnable pullCallback = () -> {
			String detailedLogCallback = "";
			// - quests are already resumed in the quests board, don't do it here
			// check quests to clean + fix
			for (UUID ref : questsToFetch) {
				detailedLogCallback += "\n- " + ref;
				// clean quests that should have been fetched but are not here
				DiscardReason reason = BoardQuests.inst().getDiscardReason(ref);
				if (reason != null) {
					if (reason.equals(DiscardReason.DISCARDED_BY_BOARD)) {
						QuestCreator.inst().getMainLogger()
								.warning("Board discarded quest "
										+ user.getActiveQuests().streamResult(str -> str.filter(e -> e.getValue().equals(ref)).findFirst().map(e -> e.getKey()))
												.orElse("null")
										+ "/" + ref + " for player " + Bukkit.getOfflinePlayer(user.getUniqueId()).getName() + "/" + user.getUniqueId());
					}
					detailedLogCallback += " | discarded for " + reason.toString();
					if (reason.mustClean()) {
						detailedLogCallback += " | cleaning";
						user.cleanQuest(ref);
					}
					continue;
				}
				detailedLogCallback += " | NOT discarded";
				// log
				Quest quest = BoardQuests.inst().getCachedValue(ref);
				if (quest != null) {
					detailedLogCallback += " | is present, " + quest.getModelId();
					// also maybe fix the fact that the player isn't there in the quest for some reason (Nolan loading bug #816)
					quest.fixPlayerIfEmpty(user.getUniqueId());
				} else {
					detailedLogCallback += " | is NOT present";
				}

			}

			// clean last progressed quests
			user.cleanLastProgressedQuests();

			// player is connected
			Player player = Bukkit.getPlayer(user.getUniqueId());
			if (player != null) {
				// auto start new quests
				QuestUtilsFlowStart.autoStartQuests(player);
				PoolUtils.attemptProcessAll(player);
				// progress quest with join event
				PlayerJoinEvent joinEvent = joinEvents.remove(user.getUniqueId());
				if (joinEvent != null) {
					WorkerQC.inst().copyQuestsToProcess(joinEvent, player).forEach(quest -> {
						QuestUtilsProgress.progressAttemptQuest(quest, EventRegistry.inst().PLAYER_JOIN, joinEvent, joinEvent.getPlayer());
					});
				}
				// update scoreboard
				WorkerQC.inst().getScoreboardManager().start(player);
			}

			// log
			LogUtils.log(LogType.USER_QUESTS_FETCHED, Bukkit.getOfflinePlayer(user.getUniqueId()), detailedLogCallback);

			// callback
			if (callback != null) {
				callback.run();
			}
		};

		if (questsToFetch.isEmpty()) {
			pullCallback.run();
		} else {
			BoardQuests.inst().pullElements(thread, questsToFetch, () -> {
				user.getCachedActiveQuests().forEach(q -> {
					if (questsToFetch.contains(q.getUniqueId())) {
						q.refreshPlayersCache(true);
					}
				});
				pullCallback.run();
			});
		}
	}

	@Override
	protected void beforeDisposeCacheElement(BukkitThread thread, UUID reference, UserQC user) {
		// not loaded
		if (user == null) {
			return;
		}

		// dispose quests with no more players OR quests where he's leader and must dispose on disconnect
		String detailedLog = "\n- must dispose quests";
		Set<UUID> questsReferences = new HashSet<>();
		for (Quest quest : user.getCachedActiveQuests()) {
			List<Player> online = quest.getPlayers().stream().map(pl -> Bukkit.getPlayer(pl))
					.filter(pl -> pl != null && !pl.getUniqueId().equals(user.getUniqueId())).collect(Collectors.toList());
			if (online.isEmpty()
					|| (quest.getLeader().equals(user.getUniqueId()) && quest.getModel().getDisposeOnLeaderDisconnect().parseGeneric().orElse(true))) {
				questsReferences.add(quest.getUniqueId());
				detailedLog += " | " + quest.getModelId() + " (" + quest.getUniqueId() + ")";
			} else {
				detailedLog += " | " + quest.getModelId() + " (" + quest.getUniqueId() + ")" + ", NOT disposing, " + online.size() + "/"
						+ quest.getLeader().equals(user.getUniqueId()) + "/" + quest.getModel().getDisposeOnLeaderDisconnect().parseGeneric().orElse(true);
				// bungee : mark quest as to be disposed only if he reconnects somewhere else
				BungeeHandler.ifPresentDo(bungee -> {
					bungee.mightDisposeQuestsIfLeaderReconnect.computeIfAbsent(reference, __ -> new HashSet<>()).add(quest.getUniqueId());
				});
			}
			QuestCreator.inst().operateAsyncLater(() -> quest.refreshPlayersCache(true), 5);
		}
		LogUtils.log(LogType.USER_DISPOSING_QUESTS, Bukkit.getOfflinePlayer(reference), detailedLog);
		BoardQuests.inst().disposeCacheElements(thread, questsReferences, () -> LogUtils.log(LogType.USER_DISPOSED_QUESTS, Bukkit.getOfflinePlayer(reference))); // this
																																									// will
																																									// pause
																																									// quests
																																									// and
																																									// save
																																									// them

		// not online
		Player player = Bukkit.getPlayer(reference);
		if (player == null) {
			return;
		}

		// leave awaiting quests
		CoopUtils.quitCoop(player, null);

		// leave quest queue
		QueuedQuest quest = WorkerQC.inst().getQueuedQuest(player);
		if (quest != null && WorkerQC.inst().dequeueQuest(quest) != -1) {
			TextQC.messageQueueLeave.replace("{quest}", () -> quest.getModel().getDisplayName().parse(quest).orNull()).send(quest.getParty());
		}

		// remove quest journal
		JournalUtils.remove(player);

		// stop scoreboard
		WorkerQC.inst().getScoreboardManager().stop(player);

		// stop functional quests
		WorkerQC.inst().getFunctionalQuests(player).copyValues().forEach(q -> QuestUtilsFlowStop.stopQuest(q, false));
	}

	@Override
	protected void beforePushElements(BukkitThread thread, Set<UUID> references) {
		references.forEach(ref -> {
			UserQC.forCached(ref, user -> {
				LogUtils.log(LogType.USER_PUSHING, Bukkit.getOfflinePlayer(ref), user);
			});
		});
	}

	@Override
	protected void disposedCacheElement(UUID reference) {
		LogUtils.log(LogType.USER_DISPOSED, Bukkit.getOfflinePlayer(reference));
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- json
	// ----------------------------------------------------------------------------------------------------

	@Override
	protected ConnectorKeyed<UUID, UserQC> createConnectorJson() {
		return new ConnectorKeyedJson<UUID, UserQC>(this) {

			@Override
			public File getRoot() {
				return QuestCreator.inst().getDataFile("data_v6/users/");
			}

			@Override
			public File getFile(UUID key) {
				return QuestCreator.inst().getDataFile("data_v6/users/" + key + ".json");
			}

			@Override
			public UUID getKey(File file) {
				return ObjectUtils.uuidOrNull(FileUtils.getSimpleName(file));
			}

		};
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- mysql
	// ----------------------------------------------------------------------------------------------------

	private ConnectorKeyedSQL<UUID, UserQC> createConnectorSQL(SQLHandler handler) {
		return new ConnectorKeyedSQL<UUID, UserQC>(this, handler) {

			@Override
			public String keyName() {
				return "user_uuid";
			}

			@Override
			protected UUID decodeKey(String raw) {
				return UUID.fromString(raw); // row can't contain an invalid UUID, since the query was built from a valid UUID object
			}

			@Override
			protected UserQC decodeValue(String jsonData) {
				return QuestCreator.inst().getGson().fromJson(jsonData, UserQC.class);
			}

			@Override
			protected String encodeValue(UserQC value) {
				return QuestCreator.inst().getGson().toJson(value);
			}

			@Override
			protected void logPulled(UUID key, UserQC value, String rawKey, String rawValue) {
				LogUtils.log(LogType.USER_QUERY_FETCH_RESULT, Bukkit.getOfflinePlayer(key), "Read user :\n- " + rawKey + "\n- " + rawValue);
			}

			@Override
			protected void logPullQuery(Set<UUID> references, Query query) {
				String playerLog = query.logToString();
				for (UUID reference : references) {
					LogUtils.log(LogType.USER_QUERY_FETCH, Bukkit.getOfflinePlayer(reference), playerLog);
				}
			}

			@Override
			protected void logPush(Collection<? extends UUID> references, Query query) {
				for (UUID reference : references) {
					LogUtils.log(LogType.USER_QUERY_PUSH, Bukkit.getOfflinePlayer(reference), query.logToString(reference.toString()));
				}
			}

		};
	}

	@Override
	protected ConnectorKeyed<UUID, UserQC> createConnectorMySQL() {
		return createConnectorSQL(new MySQLHandler(ConfigGCore.createMySQLConnector(getPlugin())));
	}

	@Override
	protected ConnectorKeyed<UUID, UserQC> createConnectorSQLite() {
		return createConnectorSQL(new SQLiteHandler(getPlugin(), QuestCreator.inst().getDataFile("data_v6/users.sqlite.db")));
	}

}
