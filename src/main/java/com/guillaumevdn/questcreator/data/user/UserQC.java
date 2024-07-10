package com.guillaumevdn.questcreator.data.user;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.AtomicRef;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.frame.ElementTimeFrame;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperBoolean;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.setting.ToggleSetting;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsPreconditions;

/**
 * @author GuillaumeVDN
 */
public final class UserQC {

	private final UUID playerUUID;

	private RWLowerCaseHashMap<UUID> activeQuests;
	private RWArrayList<UUID> lastProgressedQuests = new RWArrayList<>(5); // index 0 is always the latest
	private RWLowerCaseHashMap<Pair<QuestEndType, Long>> awaitingEndObjects = new RWLowerCaseHashMap<>(1, 1f); // value is <end type, ended epoch> so we can
																												// retrieve the history
	private RWLowerCaseHashMap<Integer> awaitingPoolRewards = new RWLowerCaseHashMap<>(1, 1f); // value is the streak to be given
	private RWLowerCaseArrayList awaitingGroupRewards = new RWLowerCaseArrayList(1);
	private QuestHistory questHistory = new QuestHistory();
	private QuestPools questPools = new QuestPools();
	private RWLowerCaseHashMap<String> variables = new RWLowerCaseHashMap<>(1, 1f);
	private RWLowerCaseHashMap<Integer> functionalQuestsCompletions = new RWLowerCaseHashMap<>(1, 1f);

	private AtomicRef<Boolean> journalToggle = AtomicRef.of(ConfigQC.defaultUserSettings.getOrDefault(ToggleSetting.JOURNAL, true));
	private AtomicRef<Boolean> gpsToggle = AtomicRef.of(ConfigQC.defaultUserSettings.getOrDefault(ToggleSetting.GPS, true));
	private AtomicRef<Boolean> actionbarToggle = AtomicRef.of(ConfigQC.defaultUserSettings.getOrDefault(ToggleSetting.ACTIONBAR, true));
	private AtomicRef<Boolean> bossbarToggle = AtomicRef.of(ConfigQC.defaultUserSettings.getOrDefault(ToggleSetting.BOSSBAR, true));
	private AtomicRef<Boolean> scoreboardToggle = AtomicRef.of(ConfigQC.defaultUserSettings.getOrDefault(ToggleSetting.SCOREBOARD, true));
	private AtomicRef<Boolean> titleToggle = AtomicRef.of(ConfigQC.defaultUserSettings.getOrDefault(ToggleSetting.TITLE, true));

	UserQC(UUID playerUUID) {
		this.playerUUID = playerUUID;
		this.activeQuests = new RWLowerCaseHashMap<>(5, 1f);
	}

	public UserQC(UUID playerUUID, RWLowerCaseHashMap<UUID> activeQuests, RWArrayList<UUID> lastProgressedQuests,
			RWLowerCaseHashMap<Pair<QuestEndType, Long>> awaitingEndObjects, RWLowerCaseHashMap<Integer> awaitingPoolRewards,
			RWLowerCaseArrayList awaitingGroupRewards, QuestHistory questHistory, QuestPools questPools, RWLowerCaseHashMap<String> variables,
			RWLowerCaseHashMap<Integer> functionalQuestsCompletions, boolean journalToggle, boolean gpsToggle, boolean actionbarToggle, boolean bossbarToggle,
			boolean scoreboardToggle, boolean titleToggle) {
		this.playerUUID = playerUUID;
		this.activeQuests = activeQuests;
		this.lastProgressedQuests = lastProgressedQuests;
		this.awaitingEndObjects = awaitingEndObjects;
		this.awaitingPoolRewards = awaitingPoolRewards;
		this.awaitingGroupRewards = awaitingGroupRewards;
		this.questHistory = questHistory;
		this.questPools = questPools;
		this.variables = variables;
		this.functionalQuestsCompletions = functionalQuestsCompletions;
		this.journalToggle.set(journalToggle);
		this.gpsToggle.set(gpsToggle);
		this.actionbarToggle.set(actionbarToggle);
		this.bossbarToggle.set(bossbarToggle);
		this.scoreboardToggle.set(scoreboardToggle);
		this.titleToggle.set(titleToggle);
	}

	// ----- get
	public UUID getUniqueId() {
		return playerUUID;
	}

	public Player getPlayer() {
		return Bukkit.getPlayer(playerUUID);
	}

	public RWLowerCaseHashMap<UUID> getActiveQuests() {
		return activeQuests;
	}

	public UUID getActiveQuest(String modelId) {
		return activeQuests.get(modelId);
	}

	public List<UUID> getActiveQuestsWithGroup(String groupId) {
		ElementGroup group = ConfigQC.groups.getElement(groupId).orNull();
		List<ElementModel> groupModels = group == null ? new ArrayList<>() : group.getQuests().parseGeneric().orEmptyList();
		return groupModels.stream().map(model -> activeQuests.get(model.getId())).filter(questUUID -> questUUID != null).collect(Collectors.toList());
	}

	public Quest getCachedActiveQuest(String modelId) {
		UUID questUUID = getActiveQuest(modelId);
		return questUUID == null ? null : BoardQuests.inst().getCachedValue(questUUID);
	}

	// ----- quests sorting/selecting
	private static final Comparator<Quest> displaySortQuestsComparator = Comparator
			.comparingInt((Quest q) -> q.getModel().getDisplayPriority().parse(q).orElse(Integer.MAX_VALUE));

	private static void displaySortQuests(List<Quest> quests) {
		Map<Quest, Long> lastUpdates = new HashMap<>(); // sometimes it changes while the sorting is happening ; to prevent this, we save one number for all
		quests.forEach(q -> lastUpdates.put(q, q.getLastUpdate()));
		quests.sort(displaySortQuestsComparator.thenComparingLong((Quest q) -> -lastUpdates.get(q)));
	}

	private static List<Quest> collectDisplaySortedQuests(Stream<Quest> quests) {
		List<Quest> list = quests.collect(Collectors.toList());
		displaySortQuests(list);
		return list;
	}

	private static Quest collectDisplaySortedQuest(Stream<Quest> quests) {
		List<Quest> list = quests.collect(Collectors.toList());
		if (list.isEmpty()) {
			return null;
		}
		displaySortQuests(list);
		return list.get(0);
	}

	public void forEachCachedActiveQuest(Consumer<Quest> consumer) {
		activeQuests.forEach((__, uuid) -> {
			Quest quest = BoardQuests.inst().getCachedValue(uuid);
			if (quest != null) {
				consumer.accept(quest);
			}
		});
	}

	public List<Quest> getCachedActiveQuests() {
		return activeQuests.streamResultValues(
				str -> str.map(uuid -> BoardQuests.inst().getCachedValue(uuid)).filter(quest -> quest != null).collect(Collectors.toList()));
	}

	public Quest findCachedActiveQuest(Function<Stream<Quest>, Quest> function) {
		return activeQuests.streamResultValues(str -> function.apply(str.map(uuid -> BoardQuests.inst().getCachedValue(uuid)).filter(quest -> quest != null)));
	}

	public <R> R cachedActiveQuestsStreamResult(Function<Stream<Quest>, R> function) {
		return activeQuests.streamResultValues(str -> function.apply(str.map(uuid -> BoardQuests.inst().getCachedValue(uuid)).filter(quest -> quest != null)));
	}

	public List<Quest> getDisplaySortedCachedActiveQuests() {
		return cachedActiveQuestsStreamResult(str -> collectDisplaySortedQuests(str));
	}

	public List<Quest> getDisplaySortedCachedActiveQuestsNonSecret() {
		return cachedActiveQuestsStreamResult(str -> collectDisplaySortedQuests(str.filter(quest -> quest.hasActiveBranch(true, false))));
	}

	public Quest getDisplaySortedCachedActiveQuestNonSecret(Player player) {
		return findCachedActiveQuest(
				str -> collectDisplaySortedQuest(str.filter(quest -> quest.isWorldAllowed(player.getWorld()) && quest.hasActiveBranch(true, false))));
	}

	public List<Quest> getDisplaySortedCachedActiveQuestsForScoreboard(Player player) {
		return cachedActiveQuestsStreamResult(str -> collectDisplaySortedQuests(str.filter(quest -> quest.isWorldAllowed(player.getWorld())
				&& quest.getModel().getProgressNotifyScoreboard().parse(quest).orElse(false) && quest.hasActiveBranch(true, false))));
	}

	public Quest getDisplaySortedCachedActiveQuestForScoreboard(Player player) {
		return findCachedActiveQuest(str -> collectDisplaySortedQuest(str.filter(quest -> quest.isWorldAllowed(player.getWorld())
				&& quest.getModel().getProgressNotifyScoreboard().parse(quest).orElse(false) && quest.hasActiveBranch(true, false))));
	}

	public Quest getDisplaySortedCachedActiveQuestForActionbar(Player player) {
		return findCachedActiveQuest(str -> collectDisplaySortedQuest(str.filter(quest -> quest.isWorldAllowed(player.getWorld())
				&& quest.getModel().getProgressNotify().getActionbar().parse(quest).orNull() != null && quest.hasActiveBranch(true, false))));
	}

	public Quest getDisplaySortedCachedActiveQuestForBossbar(Player player) {
		return findCachedActiveQuest(str -> collectDisplaySortedQuest(str.filter(quest -> quest.isWorldAllowed(player.getWorld())
				&& quest.getModel().getProgressNotify().getBossbar().parse(quest).orNull() != null && quest.hasActiveBranch(true, false))));
	}

	public Quest getDisplaySortedCachedActiveQuestForTitle(Player player) {
		return findCachedActiveQuest(
				str -> collectDisplaySortedQuest(str.filter(quest -> quest.isWorldAllowed(player.getWorld())
						&& (quest.getModel().getProgressNotify().getTitle().parse(quest).orNull() != null
								|| quest.getModel().getProgressNotify().getTitleSubtitle().parse(quest).orNull() != null)
						&& quest.hasActiveBranch(true, false))));
	}

	public List<Quest> getDisplaySortedCachedActiveQuestsForGPS(Player player) {
		return cachedActiveQuestsStreamResult(
				str -> collectDisplaySortedQuests(str.filter(quest -> quest.isWorldAllowed(player.getWorld()) && quest.hasActiveBranch(false, true))));
	}

	public QuestStatus getQuestStatus(ElementModel model, Player player, Replacer replacer) {
		// active
		UUID active = getActiveQuest(model.getId());
		if (active != null) {
			if (BoardQuests.inst().getCachedValue(active) == null) { // seems to happen when a quest is discarded by bungee handler ? #1248
				return QuestStatus.UNAVAILABLE;
			}
			return QuestStatus.PROGRESS;
		} else {
			// completed
			int max = model.getMaxCompletions().parse(replacer).orElse(-1);
			if (max >= 1 && questHistory.countElements(model.getId(), CollectionUtils.asList(QuestEndType.SUCCESS)) >= max) {
				return QuestStatus.COMPLETED;
			}
			// cooldown
			else if (model.getCooldown().mustWaitUntil(model, this, replacer) != null || questPools.getTokens(model, player) == 0) {
				return QuestStatus.COOLDOWN;
			}
			// available
			else if (QuestUtilsPreconditions.check(PreconditionsContext.CHECK_QUEST_STATUS, model, new Party(player)).isValid()) {
				return QuestStatus.AVAILABLE;
			}
			// unavailable
			return QuestStatus.UNAVAILABLE;
		}
	}

	public Long getCooldownEnd(ElementModel model, Player player, Replacer replacer) {
		// model cooldown
		Long cooldownEnd = model.getCooldown().mustWaitUntil(model, this, replacer);
		if (cooldownEnd != null) {
			return cooldownEnd;
		}
		// quest pool
		if (questPools.getTokens(model, player) == 0) {
			for (ElementPool pool : ConfigQC.pools.values()) {
				if (pool.containsQuest(model.getId(), replacer) && getQuestPools().getActualTokens(model.getId()) == 0
						&& getCachedActiveQuest(model.getId()) == null) {
					Long poolEnd = getPoolCooldownEnd(pool, replacer);
					if (poolEnd != null) {
						return poolEnd;
					}
				}
			}
		}
		// we good
		return null;
	}

	public Long getPoolCooldownEnd(ElementPool pool, Replacer replacer) {
		Pair<ElementTimeFrame, Pair<ZonedDateTime, ZonedDateTime>> frame = pool.getActiveTimeFrame(replacer);
		if (frame != null) {
			long frameEnd = frame.getB().getB().toEpochSecond() * 1000L;
			if (frameEnd > System.currentTimeMillis()) {
				return frameEnd;
			}
		}
		return null;
	}

	// ----- awaiting end objects
	public RWLowerCaseHashMap<Pair<QuestEndType, Long>> consumeAwaitingEndObjects() {
		RWLowerCaseHashMap<Pair<QuestEndType, Long>> init = awaitingEndObjects;
		awaitingEndObjects = new RWLowerCaseHashMap<>(5, 1f);
		if (!init.isEmpty()) {
			setToSave();
		}
		return init;
	}

	public void addAwaitingEndObject(String modelId, QuestEndType endType, long ended) {
		awaitingEndObjects.put(modelId, Pair.of(endType, ended));
		setToSave();
	}

	// ----- pools
	public QuestPools getQuestPools() {
		return questPools;
	}

	public RWLowerCaseHashMap<Integer> consumeAwaitingPoolRewards() {
		RWLowerCaseHashMap<Integer> init = awaitingPoolRewards;
		awaitingPoolRewards = new RWLowerCaseHashMap<>(5, 1f);
		if (!init.isEmpty()) {
			setToSave();
		}
		return init;
	}

	public void addAwaitingPoolReward(ElementPool pool, int streak) {
		awaitingPoolRewards.put(pool.getId(), streak);
		setToSave();
	}

	// ----- groups
	public RWLowerCaseArrayList consumeAwaitingGroupRewards() {
		RWLowerCaseArrayList init = awaitingGroupRewards;
		awaitingGroupRewards = new RWLowerCaseArrayList(0);
		if (!init.isEmpty()) {
			setToSave();
		}
		return init;
	}

	public void addAwaitingGroupReward(ElementGroup group) {
		awaitingGroupRewards.add(group.getId());
		setToSave();
	}

	// ----- history
	public QuestHistory getQuestHistory() {
		return questHistory;
	}

	// ----- variables
	public boolean hasVariable(String variable) {
		return variables.containsKey(variable);
	}

	public void iterateVariables(BiConsumer<String, String> consumer) {
		variables.forEach(consumer);
	}

	public String getVariable(String variable) {
		String value = variables.get(variable);
		return value != null ? value : ConfigQC.defaultVariables.getOrDefault(variable, "0");
	}

	public double getVariableAsDouble(String variable) {
		Double value = NumberUtils.doubleOrNull(getVariable(variable));
		return value != null ? value : 0d;
	}

	public int getFunctionalQuestCompletions(String modelId) {
		return functionalQuestsCompletions.getOrDefault(modelId, 0);
	}

	public boolean isJournalToggle() {
		return journalToggle.get();
	}

	public boolean isGPSToggle() {
		return gpsToggle.get();
	}

	public boolean isActionbarToggle() {
		return actionbarToggle.get();
	}

	public boolean isBossbarToggle() {
		return bossbarToggle.get();
	}

	public boolean isScoreboardToggle() {
		return scoreboardToggle.get();
	}

	public boolean isTitleToggle() {
		return titleToggle.get();
	}

	// ----- set
	public void setVariable(String variable, String value) {
		if (value == null) {
			deleteVariable(variable);
		} else if (variables.replaceIfNot(variable, value)) {
			setToSave();
		}
	}

	public void deleteVariable(String variable) {
		if (variables.remove(variable) != null) {
			setToSave();
		}
	}

	public void alterFunctionalQuestCompletions(String modelId, int delta) {
		functionalQuestsCompletions.compute(modelId, (__, current) -> current == null ? delta : current + delta);
		setToSave();
	}

	public void setJournalToggle(boolean journalToggle) {
		this.journalToggle.set(journalToggle);
		setToSave();
	}

	public void setGPSToggle(boolean gpsToggle) {
		this.gpsToggle.set(gpsToggle);
		setToSave();
	}

	public void setActionbarToggle(boolean actionbarToggle) {
		this.actionbarToggle.set(actionbarToggle);
		setToSave();
	}

	public void setBossbarToggle(boolean bossbarToggle) {
		this.bossbarToggle.set(bossbarToggle);
		setToSave();
	}

	public void setScoreboardToggle(boolean scoreboardToggle) {
		this.scoreboardToggle.set(scoreboardToggle);
		setToSave();
	}

	public void setTitleToggle(boolean titleToggle) {
		this.titleToggle.set(titleToggle);
		setToSave();
	}

	public void setActiveQuestLeader(String modelId, UUID questUUID) {
		activeQuests.put(modelId, questUUID);
		setToSave();
	}

	public void setActiveQuestCoop(UUID questUUID, String modelId) {
		activeQuests.put(modelId, questUUID);
		setToSave();
	}

	public void removeActiveQuest(String modelId) {
		UUID removed = activeQuests.remove(modelId);
		if (removed != null) {
			lastProgressedQuests.remove(removed);
			setToSave();
		}
	}

	public void setLastProgressedQuest(UUID questUUID) {
		if (!lastProgressedQuests.isEmpty() && lastProgressedQuests.get(0).equals(questUUID)) {
			return; // already the last progressed quest ; useless to save for this #2184
		}
		lastProgressedQuests.remove(questUUID);
		lastProgressedQuests.add(0, questUUID);
		setToSave();
	}

	public void cleanQuest(UUID questUUID) {
		WrapperBoolean mustSave = WrapperBoolean.of(true);
		if (lastProgressedQuests.remove(questUUID)) {
			mustSave.set(true);
		}
		activeQuests.iterateAndModify((modelId, uuid, iter) -> {
			if (uuid.equals(questUUID)) {
				iter.remove();
				mustSave.set(true);
			}
		});
		if (mustSave.get()) {
			setToSave();
		}
	}

	public void cleanLastProgressedQuests() {
		WrapperBoolean removed = WrapperBoolean.of(false);
		lastProgressedQuests.iterate((uuid, it) -> {
			if (!activeQuests.containsValue(uuid)) {
				it.remove();
				removed.set(true);
			}
		});
		if (removed.get()) {
			setToSave();
		}
	}

	// ----- data
	public void setToSave() {
		BoardUsersQC.inst().addCachedToSave(playerUUID);
	}

	public void write(DataIO writer) throws Throwable {
		writer.write("uuid", playerUUID);
		// quests
		writer.writeObject("activeQuests", w -> activeQuests.forEach((modelId, questUUID) -> w.write(modelId, questUUID)));
		writer.writeSerializedList("lastProgressedQuests", lastProgressedQuests.copy());
		writer.writeObject("awaitingEndObjects", w -> awaitingEndObjects.forEach((modelId, endType) -> w.write(modelId, endType)));
		writer.writeObject("awaitingPoolRewards", w -> awaitingPoolRewards.forEach((modelId, streak) -> w.write(modelId, streak)));
		writer.writeSerializedList("awaitingGroupRewards", awaitingGroupRewards);
		// quest history
		writer.writeObject("questHistory", w -> questHistory.write(w));
		// quest pools
		writer.writeObject("questPools", w -> questPools.write(w));
		// variables
		writer.writeObject("variables", w -> variables.forEach((variable, value) -> w.write(variable, value)));
		// functional quests completions
		writer.writeObject("functionalQuestsCompletions", w -> functionalQuestsCompletions.forEach((modelId, completions) -> w.write(modelId, completions)));
		// toggles
		writer.write("journalToggle", isJournalToggle());
		writer.write("gpsToggle", isGPSToggle());
		writer.write("actionbarToggle", isActionbarToggle());
		writer.write("bossbarToggle", isBossbarToggle());
		writer.write("scoreboardToggle", isScoreboardToggle());
		writer.write("titleToggle", isTitleToggle());
	}

	// ----- static data
	public static void fetch(Player key, Consumer<UserQC> consumer) {
		BoardUsersQC.inst().fetchValue(key.getUniqueId(), consumer, null, false, true);
	}

	public static final RWHashMap<UUID, RWArrayList<Consumer<Runnable>>> offlineActionsQueue = new RWHashMap<>(5, 1f); // this avoids data being overwritten by
																														// multiples commands ran simultaneously
																														// on the same player

	public static void process(UUID key, Consumer<UserQC> processor) {
		// already loaded if online
		UserQC cached = cachedOrNull(key);
		if (cached != null) {
			processor.accept(cached);
		}
		// process async and load quests if offline
		else {
			offlineActionsQueue.computeIfAbsent(key, __ -> new RWArrayList<>(5)).add(whenDone -> {
				BoardUsersQC.inst().fetchValue(key, user -> {
					try {
						processor.accept(user);
						if (Bukkit.getPlayer(key) == null) {
							BoardUsersQC.inst().disposeCacheElements(BukkitThread.ASYNC, CollectionUtils.asSet(key), () -> whenDone.run());
						} else {
							whenDone.run();
						}
					} catch (Throwable error) {
						error.printStackTrace();
						whenDone.run();
					}
				}, () -> new UserQC(key), false, true);
			});
		}
	}

	public static void processWithQuests(UUID key, Consumer<UserQC> processor) {
		// already loaded if online
		UserQC cached = cachedOrNull(key);
		if (cached != null) {
			processor.accept(cached);
		}
		// process async and load quests if offline
		else {
			offlineActionsQueue.computeIfAbsent(key, __ -> new RWArrayList<>(5)).add(whenDone -> {
				BoardUsersQC.inst().fetchValue(key, user -> {
					BoardQuests.inst().markAsProcessingWithQuests(key, true);
					BoardUsersQC.inst().pullQuests(BukkitThread.ASYNC, user, () -> {
						try {
							processor.accept(user);
							BoardQuests.inst().markAsProcessingWithQuests(key, false);
							if (Bukkit.getPlayer(key) == null) {
								BoardUsersQC.inst().disposeCacheElements(BukkitThread.ASYNC, CollectionUtils.asSet(key), () -> {
									whenDone.run();
								}); // this will dispose quests as well
							} else {
								whenDone.run();
							}
						} catch (Throwable error) {
							error.printStackTrace();
							whenDone.run();
						}
					});
				}, () -> new UserQC(key), false, true);
			});
		}
	}

	public static UserQC cachedOrNull(Player key) {
		return key == null ? null : cachedOrNull(key.getUniqueId());
	}

	public static UserQC cachedOrNull(UUID key) {
		return BoardUsersQC.inst().getCachedValue(key);
	}

	public static void forCached(Player key, Consumer<UserQC> ifCached) {
		UserQC user = cachedOrNull(key);
		if (user != null) {
			ifCached.accept(user);
		}
	}

	public static void forCached(UUID key, Consumer<UserQC> ifCached) {
		UserQC user = cachedOrNull(key);
		if (user != null) {
			ifCached.accept(user);
		}
	}

	public static <T> T forCached(Player key, Function<UserQC, T> ifCached, T def) {
		UserQC user = cachedOrNull(key);
		return user == null ? def : ifCached.apply(user);
	}

}
