package com.guillaumevdn.questcreator;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerMoveEvent;

import com.guillaumevdn.gcore.lib.collection.PositionCache;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.function.ThrowableSupplier;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Triple;
import com.guillaumevdn.gcore.lib.wrapper.WrapperBoolean;
import com.guillaumevdn.questcreator.api.QueueChangePositionEvent;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.checkpoint.element.ElementCheckpoint;
import com.guillaumevdn.questcreator.lib.coop.Coop;
import com.guillaumevdn.questcreator.lib.coop.CoopUtils;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.element.container.ElementPositionStay;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.queue.QueueUtils;
import com.guillaumevdn.questcreator.lib.queue.QueuedQuest;
import com.guillaumevdn.questcreator.lib.scoreboard.ScoreboardManager;
import com.guillaumevdn.questcreator.lib.scoreboard.ScoreboardMode;

/**
 * @author GuillaumeVDN
 */
public final class WorkerQC {

	public WorkerQC(ScoreboardMode mode, Map<String, List<Triple<Party, QuestStartCause, Integer>>> reloadingQueue) throws Throwable {
		this.scoreboardManager = mode.createManager();
		if (reloadingQueue != null && !reloadingQueue.isEmpty()) {
			reloadingQueue.forEach((modelId, queue) -> {
				ElementModel model = ConfigQC.models.getElement(modelId).orNull();
				if (model != null) {
					queue.forEach(quest -> queueQuest(new QueuedQuest(model, quest.getA(), quest.getB(), quest.getC())));
				}
			});
			QueueUtils.attemptStart();
		}
	}

	// ----- quests - shared
	private final Object __VALUE = new Object(); // use a weak map with a dummy value to not worry about stopped quests
	private final Set<AbstractQuest> NONE = Collections.unmodifiableSet(new HashSet<>());

	private RWHashMap<Class, RWWeakHashMap<AbstractQuest, Object>> questsToProcessEvent = new RWHashMap<>(10, 1f);
	private RWHashMap<Class, RWWeakHashMap<Player, RWWeakHashMap<AbstractQuest, Object>>> questsToProcessEventByPlayer = new RWHashMap<>(10, 1f);
	private RWWeakHashMap<AbstractQuest, Object> questsToProcessTimer = new RWWeakHashMap<>(5, 1f);
	private RWWeakHashMap<UUID, RWArrayList<Quest>> awaitingPluginActiveSavingQuests = new RWWeakHashMap<>(5, 1f);

	public boolean hasQuestsToProcess(Event event, UUID withPlayer) {
		return hasQuestsToProcess(event.getClass(), withPlayer);
	}

	public boolean hasQuestsToProcess(Class<? extends Event> eventClass, UUID withPlayer) {
		RWWeakHashMap<AbstractQuest, Object> toProcess = questsToProcessEvent.get(eventClass);
		return toProcess != null && toProcess.streamResultKeys(s -> s.anyMatch(quest -> quest.isPlayer(withPlayer)));
	}

	public boolean hasQuestsToProcess(UUID withPlayer) {
		if (questsToProcessEvent.streamResultValues(str -> str.anyMatch(map -> map.streamResultKeys(st -> st.anyMatch(q -> q.isPlayer(withPlayer)))))) {
			return true;
		}
		if (questsToProcessTimer.streamResultKeys(st -> st.anyMatch(q -> q.isPlayer(withPlayer)))) {
			return true;
		}
		return false;
	}

	public Set<AbstractQuest> copyQuestsToProcess(Class<? extends Event> event) {
		RWWeakHashMap<AbstractQuest, Object> toProcess = questsToProcessEvent.get(event);
		return toProcess == null ? NONE : toProcess.copyKeys();
	}

	public Set<AbstractQuest> copyQuestsToProcess(Event event, Player withPlayer) {
		RWWeakHashMap<Player, RWWeakHashMap<AbstractQuest, Object>> byPlayer = questsToProcessEventByPlayer.get(event.getClass());
		if (byPlayer == null) {
			return NONE;
		}
		RWWeakHashMap<AbstractQuest, Object> toProcess = byPlayer.get(withPlayer);
		return toProcess == null ? NONE : toProcess.copyKeys();
	}

	public Set<AbstractQuest> copyQuestsToProcess(Event event, Collection<Player> withOneOfPlayers) {
		RWWeakHashMap<Player, RWWeakHashMap<AbstractQuest, Object>> byPlayer = questsToProcessEventByPlayer.get(event.getClass());
		if (byPlayer == null) {
			return NONE;
		}
		Set<AbstractQuest> result = new HashSet<>();
		for (Player withPlayer : withOneOfPlayers) {
			RWWeakHashMap<AbstractQuest, Object> toProcess = byPlayer.get(withPlayer);
			if (toProcess != null) {
				result.addAll(toProcess.copyKeys());
			}
		}
		return result;
	}

	public Set<AbstractQuest> copyQuestsToProcessTimer() {
		return questsToProcessTimer.copyKeys();
	}

	public RWArrayList<Quest> consumeAwaitingPluginActiveSavingQuests(UUID player) {
		return awaitingPluginActiveSavingQuests.remove(player);
	}

	public void setAwaitingPluginActiveSavingQuests(UUID player, Quest quest) {
		awaitingPluginActiveSavingQuests.computeIfAbsent(player, __ -> new RWArrayList<>(5)).add(quest);
	}

	public void refreshQuestToProcess(AbstractQuest quest) {
		logSpam(quest, null, null, () -> "Refreshing to process");

		// remove to process
		questsToProcessTimer.remove(quest);
		questsToProcessEvent.iterateAndModify((eventClass, eventQuests, iter) -> {
			if (eventQuests.remove(quest) != null && eventQuests.isEmpty()) {
				iter.remove(); // entirely remove this event from the map since there are no others awaiting
			}
		});
		questsToProcessEventByPlayer.iterateAndModify((eventClass, eventByPlayer, it1) -> {
			eventByPlayer.iterateAndModify((player, eventQuests, it2) -> {
				if (eventQuests.remove(quest) != null && eventQuests.isEmpty()) {
					it2.remove(); // entirely remove this event from the map since there are no others awaiting
				}
			});
			if (eventByPlayer.isEmpty()) {
				it1.remove();
			}
		});

		// re-add with current state
		if (!quest.isStopping() && quest.getState().isRunning()) {
			logSpam(quest, null, null, () -> "Refreshing to process : re-adding");

			Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
			WrapperBoolean timer = WrapperBoolean.of(false);

			// update progress sync
			quest.updateNextProgressSync();

			// maybe update timer because of the quest itself
			if (!questsToProcessTimer.containsKey(quest)) {
				// checkpoint restore conditions
				ElementCheckpoint checkpoint = quest.getCheckpoint() != null ? quest.getCheckpoint().getElement(quest) : null;
				if (checkpoint != null && (checkpoint.getRestoreConditions().getConditions().size() != 0
						|| checkpoint.getIndividualRestoreConditions().getConditions().size() != 0)) {
					questsToProcessTimer.put(quest, __VALUE);
					timer.set(true);
				} else {
					// quest limit
					if (regularQuest != null && regularQuest.getModel().getTimeLimit().readContains()
							&& regularQuest.getModel().getTimeLimit().getDuration().parse(quest).orNull() != null) {
						questsToProcessTimer.put(quest, __VALUE);
						timer.set(true);
					}
				}
			}

			// update with objects
			quest.iterateBranches((__, branch) -> setToProcess(quest, branch, timer.get()));
			if (regularQuest != null) {
				quest.iterateBranches((__, branch) -> setToProcess(quest, branch, timer.get()));
				regularQuest.iterateIndividualBranches((individual, __, branch) -> setToProcess(quest, branch, timer.get()));
			}

			// log timer
			if (questsToProcessTimer.containsKey(quest)) {
				logSpam(quest, null, null, () -> "Set to process : timer");
			}
		}
	}

	private void setToProcess(AbstractQuest quest, Branch branch, boolean timer) {
		// limits
		if (branch.getWaitTicks() > 0 || branch.getTimeLimitTicks() > 0) {
			questsToProcessTimer.put(quest, __VALUE);
		}

		// process objects
		for (AbstractElementQuestObject object : branch.getObjects(quest)) {
			QuestObjectTypeEvent typeEvent = ObjectUtils.castOrNull(object.getType(), QuestObjectTypeEvent.class);
			if (typeEvent != null) {
				questsToProcessEvent.computeIfAbsent(typeEvent.getEvent().getEventClass(), __ -> new RWWeakHashMap<>(5, 1f)).put(quest, __VALUE);
				quest.getOnlinePlayers().forEach(pl -> {
					questsToProcessEventByPlayer.computeIfAbsent(typeEvent.getEvent().getEventClass(), __ -> new RWWeakHashMap<>(5, 1f))
							.computeIfAbsent(pl, __ -> new RWWeakHashMap<>(5, 1f)).put(quest, __VALUE);
				});
				logSpam(quest, null, null, () -> "Set to process : event " + typeEvent.getEvent().getEventClass().getSimpleName());
			}
			if (!timer) {
				// is a timer object
				if (typeEvent == null) {
					timer = true;
				} else {
					// diverge object (must resent choices from time to time)
					if (object.getType().getId().contains("DIVERGE")) {
						timer = true;
					} else {
						// position stay
						ElementPositionStay positionStay = object.getElementAs("position_stay");
						if (positionStay != null && positionStay.readContains()) {
							timer = true;
						} else {
							ElementQuestObject regularObject = ObjectUtils.castOrNull(object, ElementQuestObject.class);
							// update notify
							if (regularObject != null && !regularObject.getUpdateNotify().isNotifyEmpty()) {
								timer = true;
							}
						}
					}
				}
				if (timer) {
					questsToProcessTimer.put(quest, __VALUE);
				}
			}
		}
	}

	/*
	 * public void executeAsync(ThrowableRunnable runnable) { toExecuteAsync.add(runnable); }
	 * 
	 * @Nullable public ThrowableRunnable consumeExecuteAsync() { return toExecuteAsync.consumeFirst(); }
	 */

	// ----- valuesCache
	private RWWeakHashMap<Player, RWHashMap<ElementActivator, Set<ElementModel>>> autoActivatorsCache = new RWWeakHashMap<>(1, 1f); // shared, might cause
																																	// problems at high player
																																	// count ? (group rewards)
																																	// so RW
	private RWWeakHashMap<Player, RWHashMap<ElementModel, Set<ElementGroup>>> modelsGroupsCache = new RWWeakHashMap<>(1, 1f);

	private RWLowerCaseHashMap<PositionCache<Object>> playerIgnitedBlocks = new RWLowerCaseHashMap<>(5, 1f);

	public RWHashMap<ElementActivator, Set<ElementModel>> getAutoActivatorsCache(Player player) {
		return autoActivatorsCache.computeIfAbsent(player, __ -> new RWHashMap<>(1, 1f));
	}

	public RWHashMap<ElementModel, Set<ElementGroup>> getModelsGroupsCache(Player player) {
		return modelsGroupsCache.computeIfAbsent(player, __ -> new RWHashMap<>(1, 1f));
	}

	public void cachePlayerModels(Player player) {
		Map<ElementActivator, Set<ElementModel>> activatorsCache = autoActivatorsCache.compute(player, (__, cache) -> {
			if (cache != null)
				cache.clear();
			return cache == null ? new RWHashMap<>(1, 1f) : cache;
		});
		Map<ElementModel, Set<ElementGroup>> groupsCache = modelsGroupsCache.compute(player, (__, cache) -> {
			if (cache != null)
				cache.clear();
			return cache == null ? new RWHashMap<>(1, 1f) : cache;
		});
		ConfigQC.groups.values().forEach(group -> {
			if (group.getLoadErrors().isEmpty()) {
				for (ElementModel model : group.getQuests().parseGeneric().orEmptyList()) {
					if (model.getLoadErrors().isEmpty()) {
						groupsCache.computeIfAbsent(model, __ -> new HashSet<>()).add(group);
					}
				}
			}
		});
		Replacer replacer = Replacer.justPlayer(player);
		ConfigQC.models.values().forEach(model -> {
			if (model.getLoadErrors().isEmpty()) {
				// activators
				for (ElementActivator activator : model.getActivators().parse(replacer).orEmptyList()) {
					if (activator.getType().equals(ActivatorTypes.inst().AUTO) || activator.getType().equals(ActivatorTypes.inst().POSITION)) {
						activatorsCache.computeIfAbsent(activator, __ -> new HashSet<>()).add(model);
						break;
					}
				}
			}
		});
	}

	public boolean wasIgnitedByPlayer(BlockState block) {
		PositionCache<Object> cache = playerIgnitedBlocks.get(block.getWorld().getName());
		return cache != null && cache.contains(block);
	}

	public void setIgnitedByPlayer(BlockState block) {
		playerIgnitedBlocks.computeIfAbsent(block.getWorld().getName(), __ -> new PositionCache<Object>()).add(block, __VALUE);
	}

	public void removeIgnitedByPlayer(Block block) {
		PositionCache<Object> cache = playerIgnitedBlocks.get(block.getWorld().getName());
		if (cache != null) {
			cache.remove(block);
		}
	}

	// ----- logs
	private RWHashSet<Player> logSpam = new RWHashSet<>(5);
	{
		Player guigui = Bukkit.getPlayer("GuillaumeVDN"); // set log spam if dev
		if (guigui != null) {
			logSpam.add(guigui);
		}
	}

	private WeakHashMap<Player, Long> lastPlayerMoveEventSpam = new WeakHashMap<>();

	public boolean isLogSpam(Player player) {
		return logSpam.contains(player);
	}

	public boolean toggleLogSpam(Player player) {
		if (logSpam.add(player))
			return true;
		logSpam.remove(player);
		return false;
	}

	public void logSpam(AbstractQuest quest, Event event, Player specificPlayer, ThrowableSupplier<String> messageBuilder) {
		// log spam the specific player
		if (specificPlayer != null) {
			// player move event : prevent spam
			if (event != null && event instanceof PlayerMoveEvent) {
				long delay = System.currentTimeMillis() - lastPlayerMoveEventSpam.computeIfAbsent(specificPlayer, __ -> System.currentTimeMillis());
				if (delay < 5000L) {
					return;
				}
				lastPlayerMoveEventSpam.put(specificPlayer, System.currentTimeMillis());
			}
			// spam
			doLogSpam(quest, specificPlayer, event, messageBuilder);
			return;
		}
		// log spam the specific quest
		if (quest != null) {
			quest.getOnlinePlayers().forEach(player -> doLogSpam(quest, player, event, messageBuilder));
		}
	}

	private void doLogSpam(AbstractQuest quest, Player player, Event event, ThrowableSupplier<String> messageBuilder) {
		if (player != null && isLogSpam(player)) {
			try {
				QuestCreator.inst().getLogSpamLogger().debug("[" + player.getName() + (quest == null ? "" : "/" + quest.getModelId()) + "]"
						+ (event == null ? "" : " " + event.getClass().getSimpleName() + " :") + " " + messageBuilder.get());
			} catch (Throwable exception) {
				exception.printStackTrace();
			}
		}
	}

	// ----- scoreboard
	private ScoreboardManager scoreboardManager;

	public ScoreboardManager getScoreboardManager() {
		return scoreboardManager;
	}

	// ----- coop
	private RWArrayList<Coop> coops = new RWArrayList<>(5);

	public Coop getCoop(Player player) {
		return coops.findFirst(coop -> coop.getParty().getLeader().equals(player) || coop.getParty().getCoop().contains(player)).orElse(null);
	}

	public Coop getCoop(Party party) {
		return coops.findFirst(coop -> coop.getParty().equals(party)).orElse(null);
	}

	public Coop getCoopWhereInvited(Player player) {
		return coops.findFirst(coop -> coop.getInvited().contains(player.getUniqueId())).orElse(null);
	}

	public Coop createCoop(Party party, ElementModel model, QuestStartCause startCause) {
		// create coop
		Coop coop = new Coop(new Party(party.getLeader()), model, startCause);
		coops.add(coop);
		// leader
		coop.getGuiLeader().openFor(party.getLeader(), null);
		TextQC.messageCoopCreateLeader.replace("{quest}", () -> model.getDisplayName().parse(party).orNull())
				.replace("{max}", () -> model.getMaxPlayers().parse(party).orElse(1)).send(party.getLeader());
		// coop players (GUI will be opened when adding)
		party.getCoop().forEach(coopPlayer -> CoopUtils.attemptToJoinCoop(coop, coopPlayer, true));
		// done
		return coop;
	}

	public void unregisterCoop(Coop coop) {
		coops.remove(coop);
		coop.getGuiLeader().deactivate(true);
		coop.getGuiCoop().deactivate(true);
	}

	// ----- queue
	private RWLowerCaseHashMap<RWArrayList<QueuedQuest>> questQueue = new RWLowerCaseHashMap<>(5, 1f);

	public Set<String> copyQueuedModels() {
		return questQueue.copyKeys();
	}

	public RWArrayList<QueuedQuest> getQuestQueue(String modelId) {
		return questQueue.get(modelId);
	}

	public void iterateQueuedQuests(String modelId, Consumer<QueuedQuest> consumer) {
		RWArrayList<QueuedQuest> queue = getQuestQueue(modelId);
		if (queue != null) {
			queue.forEach(consumer);
		}
	}

	public QueuedQuest getFirstQueuedQuest(ElementModel model) {
		return questQueue.computeIfAbsent(model.getId(), s -> new RWArrayList<>(5)).findFirst().orElse(null);
	}

	public int countQueue(ElementModel model) {
		return questQueue.computeIfAbsent(model.getId(), s -> new RWArrayList<>(5)).size();
	}

	public int getQueuedQuestPosition(QueuedQuest quest) {
		return getQuestQueue(quest.getModel().getId()).indexOf(quest) + 1;
	}

	public int getQueuedQuestSize(String modelId) {
		return getQuestQueue(modelId).size();
	}

	public QueuedQuest getQueuedQuest(Player player) {
		return questQueue.streamResult(s -> s
				.map(entry -> entry.getValue()
						.streamResult(s2 -> s2.filter(quest -> quest.getParty().getAllPlayers().contains(player)).findFirst().orElse(null)))
				.filter(opt -> opt != null /* #1415 */).findFirst().orElse(null));
	}

	public QueuedQuest getQueuedQuest(Party party) {
		return questQueue.streamResult(
				s -> s.map(entry -> entry.getValue().streamResult(s2 -> s2.filter(quest -> quest.getParty().equals(party)).findFirst().orElse(null)))
						.filter(opt -> opt != null /* #1415 */).findFirst().orElse(null));
	}

	public void queueQuest(QueuedQuest quest) {
		dequeueQuest(quest);
		RWArrayList<QueuedQuest> queue = questQueue.computeIfAbsent(quest.getModelId(), s -> new RWArrayList<>(5));
		int offset = quest.getFailCount() * 5;
		if (offset == 0 || offset >= queue.size()) {
			queue.add(quest);
			Bukkit.getPluginManager().callEvent(new QueueChangePositionEvent(quest, queue.size()));
		} else {
			queue.add(offset, quest);
			Bukkit.getPluginManager().callEvent(new QueueChangePositionEvent(quest, offset + 1));
		}
	}

	public int dequeueQuest(QueuedQuest quest) {
		RWArrayList<QueuedQuest> list = getQuestQueue(quest.getModelId());
		if (list != null) {
			int index = list.indexOf(quest);
			if (index != -1)
				list.remove(index);
			if (list.isEmpty()) {
				questQueue.remove(quest.getModelId());
			}
			Bukkit.getPluginManager().callEvent(new QueueChangePositionEvent(quest, 0));
			return index;
		}
		return -1;
	}

	// ----- functional quests
	private RWWeakHashMap<Player, RWLowerCaseHashMap<FunctionalQuest>> functionalQuests = new RWWeakHashMap<>(5, 1f);

	public RWLowerCaseHashMap<FunctionalQuest> getFunctionalQuests(Player player) {
		return functionalQuests.computeIfAbsent(player, __ -> new RWLowerCaseHashMap<>(5, 1f));
	}

	public Optional<FunctionalQuest> getFunctionalQuest(Player player, String modelId) {
		return Optional.of(getFunctionalQuests(player).get(modelId));
	}

	public void addFunctionalQuest(FunctionalQuest quest) {
		functionalQuests.computeIfAbsent(quest.getOnlineLeader(), __ -> new RWLowerCaseHashMap<>(5, 1f)).put(quest.getModelId(), quest);
	}

	public void removeFunctionalQuest(FunctionalQuest quest) {
		functionalQuests.computeIfAbsent(quest.getOnlineLeader(), __ -> new RWLowerCaseHashMap<>(5, 1f)).remove(quest.getModelId());
	}

	// ----- static
	public static WorkerQC inst() {
		return QuestCreator.inst().getWorker();
	}

}
