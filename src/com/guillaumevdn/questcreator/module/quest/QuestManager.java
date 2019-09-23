package com.guillaumevdn.questcreator.module.quest;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.Perm;
import com.guillaumevdn.gcore.lib.util.Handler;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.libs.me.tigerhix.lib.scoreboard.type.Scoreboard;
import com.guillaumevdn.gcore.libs.me.tigerhix.lib.scoreboard.type.SimpleScoreboard;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.api.QuestPreStartEvent;
import com.guillaumevdn.questcreator.api.QuestStartEvent;
import com.guillaumevdn.questcreator.data.PoolData;
import com.guillaumevdn.questcreator.data.PoolDataFrame;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorAuto;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorDaily;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorDelay;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorFirstConnect;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorWGRegion;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.model.RegModel;
import com.guillaumevdn.questcreator.module.pool.Pool;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.module.quest.Quest.PauseResult;
import com.guillaumevdn.questcreator.module.quest.Quest.ProgressCallback;
import com.guillaumevdn.questcreator.module.quest.Quest.ProgressResult;
import com.guillaumevdn.questcreator.util.ActionWatcher;
import com.guillaumevdn.questcreator.util.QCScoreboardHandler;
import com.guillaumevdn.questcreator.util.QuestAwaitingQueue;
import com.guillaumevdn.questcreator.util.QuestHistoryElement;

public class QuestManager {

	// base
	private Map<Player, QuestAwaiting> awaitingQuests = new HashMap<Player, QuestAwaiting>();
	private Map<UUID, Location> cameraModeLocations = new HashMap<UUID, Location>();
	private Map<Player, Quest> lastProgressedQuests = new HashMap<Player, Quest>();
	private Map<Player, Scoreboard> scoreboards = new HashMap<Player, Scoreboard>();
	private Map<UUID, Map<String, ActionWatcher<?>>> actionWatchers = new HashMap<UUID, Map<String, ActionWatcher<?>>>();

	public QuestManager() {
	}

	// get
	/**
	 * @return a map containing the current awaiting quests
	 */
	public Map<Player, QuestAwaiting> getAwaitingQuests() {
		return awaitingQuests;
	}

	/**
	 * @param leader the leader player
	 * @return an awaiting quest where the leader is the specified player, or null if none
	 */
	public QuestAwaiting getAwaitingQuestWhereLeader(Player leader) {
		return awaitingQuests.get(leader);
	}

	/**
	 * @param player the player
	 * @return the current awaiting quest of the player, or null if none
	 */
	public QuestAwaiting getAwaitingQuest(Player player) {
		QuestAwaiting quest = getAwaitingQuestWhereLeader(player);
		if (quest == null) {
			for (QuestAwaiting q : awaitingQuests.values()) {
				if (q.isPlayer(player)) {
					return q;
				}
			}
		}
		return quest;
	}

	/**
	 * @return the camera mode locations
	 */
	public Map<UUID, Location> getCameraModeLocations() {
		return cameraModeLocations;
	}

	/**
	 * @return the last progressed quest for this player (can be null)
	 */
	public Quest getLastProgressedQuest(Player player) {
		Quest quest = lastProgressedQuests.get(player);
		if (quest != null) {
			if (quest.getState().isActive()) {
				return quest;
			}
			lastProgressedQuests.remove(player);
		}
		for (Quest q : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (q.getState().isActive()) {
				lastProgressedQuests.put(player, q);
				return q;
			}
		}
		return null;
	}

	/**
	 * @return the last progressed quest that has scoreboard enabled
	 */
	public Quest getScoreboardQuest(Player player) {
		Quest quest = lastProgressedQuests.get(player);
		if (quest != null) {
			if (quest.getState().isActive() && quest.getModel().getScoreboardEnable(player)) {
				return quest;
			}
			lastProgressedQuests.remove(player);
		}
		for (Quest q : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (q.getState().isActive() && q.getModel().getScoreboardEnable(player)) {
				lastProgressedQuests.put(player, q);
				return q;
			}
		}
		return null;
	}

	/**
	 * @return the last progressed quest that has actionbar enabled
	 */
	public Quest getActionbarQuest(Player player) {
		Quest quest = lastProgressedQuests.get(player);
		if (quest != null) {
			String actionbar = quest.getActionbar();
			if (quest.getState().isActive() && actionbar != null && !actionbar.isEmpty()) {
				return quest;
			}
			lastProgressedQuests.remove(player);
		}
		for (Quest q : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			String actionbar = q.getActionbar();
			if (q.getState().isActive() && actionbar != null && !actionbar.isEmpty()) {
				lastProgressedQuests.put(player, q);
				return q;
			}
		}
		return null;
	}

	/**
	 * @return the last progressed quest that has GPS enabled
	 */
	public Quest getGpsQuest(Player player) {
		Quest quest = lastProgressedQuests.get(player);
		if (quest != null) {
			if (quest.getState().isActive() && quest.getModel().getGpsEnable(player)) {
				return quest;
			}
			lastProgressedQuests.remove(player);
		}
		for (Quest q : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (q.getState().isActive() && q.getModel().getGpsEnable(player)) {
				lastProgressedQuests.put(player, q);
				return q;
			}
		}
		return null;
	}

	/**
	 * @return a map containing the active scoreboards
	 */
	public Map<Player, Scoreboard> getScoreboards() {
		return scoreboards;
	}

	/**
	 * @return the action watcher of that class, or null if none exists
	 */
	public <K> ActionWatcher<K> getActionWatcher(UUID player, Class<K> clazz) {
		Map<String, ActionWatcher<?>> map = actionWatchers.get(player);
		return map != null ? (ActionWatcher<K>) map.get(clazz.getSimpleName()) : null;
	}

	/**
	 * Updates an action watcher
	 */
	public <K> void updateActionWatcher(UUID player, Class<K> clazz, ActionWatcher<K> watcher) {
		if (watcher == null) {
			Map<String, ActionWatcher<?>> map = actionWatchers.get(player);
			if (map != null && map.containsKey(clazz.getSimpleName())) {
				map.remove(clazz.getSimpleName());
				if (map.isEmpty()) actionWatchers.remove(player);
			}
		} else {
			Map<String, ActionWatcher<?>> map = actionWatchers.get(player);
			if (map == null) {
				map = new HashMap<String, ActionWatcher<?>>();
			}
			map.put(clazz.getSimpleName(), watcher);
			actionWatchers.put(player, map);
		}
	}

	/**
	 * Check quest progression due to a player event
	 * @param event the event to check
	 * @param player the player to check (actor of the event)
	 * @param callback the callback after checks
	 */
	public void progressAttemptPlayerEvent(Event event, Player player, final PlayerEventCheckCallback callback) {
		// ensure event and actor are valid
		if (event == null) throw new IllegalArgumentException("event can't be null");
		if (player == null) throw new IllegalArgumentException("player can't be null");
		Player actor = (Player) player;
		// check actor quests
		UserInfo actorUser = new UserInfo(actor.getUniqueId());
		List<Quest> progressedDueToEvent = new ArrayList<Quest>();
		for (final Quest quest : QuestCreator.inst().getData().getQuests().getElements(actorUser)) {
			// skip if was already progressed (coop quests for some events, for example DungeonsXL or AdvancedMobArena)
			if (progressedDueToEvent.contains(quest)) {
				continue;
			}
			// is user
			if (quest.isUser(actorUser)) {
				// player world isn't allowed so don't update this quest
				Player leader = quest.getLeader().toPlayer();
				if (!quest.getModel().isWorldAllowed(actor.getWorld().getName(), leader)) {
					continue;
				}
				// check
				boolean eventProgress = quest.progressAttempt(event, player, true, false, false, new ProgressCallback() {
					@Override
					public void callback(ProgressResult result) {
						// if no progress was made, return
						if (result.equals(ProgressResult.NO_PROGRESS)) {
							return;
						}
						// update last progressed quests for quest players
						List<Player> questPlayers = UserInfo.getOnlinePlayers(quest.getUsers());
						for (Player player : questPlayers) {
							if (result.equals(ProgressResult.PROGRESSED_QUEST)) {
								lastProgressedQuests.put(player, quest);
							} else if (result.equals(ProgressResult.PAUSED_QUEST) || result.equals(ProgressResult.STOPPED_QUEST)) {
								lastProgressedQuests.remove(player);
							}
						}
						// update actionbar and scoreboard
						quest.sendActionbar(questPlayers);
						for (Player pl : questPlayers) {
							updateScoreboard(pl);
						}
						// quest callback
						if (callback != null) {
							callback.questCallback(quest, result);
						}
					}
				});
				// progressed
				if (eventProgress) {
					progressedDueToEvent.add(quest);
				}
				// break if any progress was made due to the event and 'concurrent progression' option is disabled ; in that way, all quests will still be checked with timer
				if (eventProgress && !QuestCreator.inst().getConcurrentQuestsProgression()) {
					return;
				}
			}
		}
		// callback
		if (callback != null) {
			callback.directEventCallback(progressedDueToEvent);
		}
	}

	public static interface PlayerEventCheckCallback {

		/**
		 * Called directly after the check is over if it's in the server primary thread, or after a resync if in another thread
		 * @param quest the checked quest
		 * @param result the progress result for the quest
		 */
		public void questCallback(Quest quest, ProgressResult result);

		/**
		 * Called directly after the check is over, in the same thread is was called from
		 * @param progressedDueToEvent the quests that were progressed due to the event
		 */
		public void directEventCallback(List<Quest> progressedDueToEvent);

	}

	/**
	 * Check quest progression due to a non-player event
	 * @param event the event to check
	 * @param world the event in which the event took place, or null if none
	 * @param callback the callback after checks
	 */
	public void progressAttemptNonPlayerEvent(Event event, World world, final NonPlayerEventCheckCallback callback) {
		// ensure event is valid
		if (event == null) throw new IllegalArgumentException("event can't be null");
		// check all quests
		List<Quest> progressedDueToEvent = new ArrayList<Quest>();
		for (final Quest quest : Utils.asList(QuestCreator.inst().getData().getQuests().getAll().values())) {
			// skip if was already progressed (coop quests for some events, for example DungeonsXL or AdvancedMobArena)
			if (progressedDueToEvent.contains(quest)) {
				continue;
			}
			// world isn't allowed so don't update
			if (world != null) {
				Player leader = quest.getLeader().toPlayer();
				if (!quest.getModel().isWorldAllowed(world.getName(), leader)) {
					continue;
				}
			}
			// check
			boolean eventProgress = quest.progressAttempt(event, null, false, false, false, new ProgressCallback() {
				@Override
				public void callback(ProgressResult result) {
					// if no progress was made, return
					if (result.equals(ProgressResult.NO_PROGRESS)) {
						return;
					}
					// update last progressed quests for quest players
					List<Player> questPlayers = UserInfo.getOnlinePlayers(quest.getUsers());
					for (Player player : questPlayers) {
						if (result.equals(ProgressResult.PROGRESSED_QUEST)) {
							lastProgressedQuests.put(player, quest);
						} else if (result.equals(ProgressResult.PAUSED_QUEST) || result.equals(ProgressResult.STOPPED_QUEST)) {
							lastProgressedQuests.remove(player);
						}
					}
					// update actionbar and scoreboard
					quest.sendActionbar(questPlayers);
					for (Player pl : questPlayers) {
						updateScoreboard(pl);
					}
					// quest callback
					if (callback != null) {
						callback.questCallback(quest, result);
					}
				}
			});
			// progressed
			if (eventProgress) {
				progressedDueToEvent.add(quest);
			}
			// 'concurrent_progression' isn't relevant here, so don't take it into consideration
		}
		// callback
		if (callback != null) {
			callback.directEventCallback(progressedDueToEvent);
		}
	}

	public static interface NonPlayerEventCheckCallback {

		/**
		 * Called directly after the check is over if it's in the server primary thread, or after a resync if in another thread
		 * @param quest the checked quest
		 * @param result the progress result for the quest
		 */
		public void questCallback(Quest quest, ProgressResult result);

		/**
		 * Called directly after the check is over, in the same thread is was called from
		 * @param progressedDueToEvent the quests that were progressed due to the event
		 */
		public void directEventCallback(List<Quest> progressedDueToEvent);

	}

	/**
	 * Check quest progression due to a timer call. This method can only be called from the server primary thread.
	 * @param event the event to check
	 * @param world the event in which the event took place, or null if none
	 * @param callback the callback after checks
	 */
	public void progressAttemptTimer(final TimerCheckCallback callback) {
		// can't check timer from another thread
		if (!Bukkit.isPrimaryThread()) {
			throw new IllegalStateException("timer checks can only be made from the server primary thread");
		}
		// check all quests
		int eventProgressed = 0;
		for (final Quest quest : Utils.asList(QuestCreator.inst().getData().getQuests().getAll().values())) {
			boolean eventProgress = quest.progressAttempt(null, null, false, true, true, new ProgressCallback() {
				@Override
				public void callback(ProgressResult result) {
					// if no progress was made, return
					if (result.equals(ProgressResult.NO_PROGRESS)) {
						return;
					}
					// update last progressed quests for quest players
					List<Player> questPlayers = UserInfo.getOnlinePlayers(quest.getUsers());
					for (Player player : questPlayers) {
						if (result.equals(ProgressResult.PROGRESSED_QUEST)) {
							lastProgressedQuests.put(player, quest);
						} else if (result.equals(ProgressResult.PAUSED_QUEST) || result.equals(ProgressResult.STOPPED_QUEST)) {
							lastProgressedQuests.remove(player);
						}
					}
					// update actionbar and scoreboard
					quest.sendActionbar(questPlayers);
					for (Player pl : questPlayers) {
						updateScoreboard(pl);
					}
					// quest callback
					if (callback != null) {
						callback.questCallback(quest, result);
					}
				}
			});
			// progressed
			if (eventProgress) {
				++eventProgressed;
			}
			// 'concurrent_progression' isn't relevant here, so don't take it into consideration
		}
		// callback
		if (callback != null) {
			callback.directEventCallback(eventProgressed);
		}
	}

	public static interface TimerCheckCallback {

		/**
		 * Called directly after the check is over
		 * @param quest the checked quest
		 * @param result the progress result for the quest
		 */
		public void questCallback(Quest quest, ProgressResult result);

		/**
		 * Called directly after the check is over, in the same thread is was called from
		 * @param progressed the amount of progressed quests due to the event
		 */
		public void directEventCallback(int eventProgressed);

	}

	// quest preconditions
	public boolean preconditionsCheckModel(Model model, Player leader) {
		return model.getLastData().getLastError() == null;
	}

	public boolean preconditionsCheckModelHasActivator(Model model, Player leader) {
		RegModel reg = QuestCreator.inst().getModuleManager().getModelRegistration(model.getId());
		return reg != null && !reg.getActivators(leader).isEmpty();
	}

	public boolean preconditionsCheckStartAllowed(Model model, Player leader, boolean autoStartContext) {
		if (autoStartContext) {
			Integer max = model.getMaxPlayers(leader);
			return max == null || max <= 1;
		}
		return true;
	}

	public boolean preconditionsCheckMaxInstances(Model model, Player leader) {
		int max = model.getMaxConcurrentInstances(leader);
		return max <= 0 || QuestCreator.inst().getData().getQuests().getElements(model.getId()).size() < max;
	}

	/** @return the faulting user who has no permission, or null if all good */
	public Player preconditionsCheckNoPermission(Model model, Player leader, Collection<Player> players) {
		Perm perm = model.getPermission(leader);
		if (perm != null && !perm.getName().isEmpty()) {
			for (Player player : players) {
				if (!perm.has(player)) {
					return player;
				}
			}
		}
		return null;
	}

	/** @return the faulting user who is in a disallowed world, or null if all good */
	public Player preconditionsCheckDisallowedWorld(Model model, Player leader, Collection<Player> players) {
		// blacklist
		List<String> black = model.getWorldBlacklist(leader);
		if (black != null && !black.isEmpty()) {
			for (Player player : players) {
				if (Utils.containsIgnoreCase(black, player.getWorld().getName())) {
					return player;
				}
			}
		}
		// has whitelist
		List<String> white = model.getWorldWhitelist(leader);
		if (white != null && !white.isEmpty()) {
			for (Player player : players) {
				if (!Utils.containsIgnoreCase(white, player.getWorld().getName())) {
					return player;
				}
			}
		}
		// no whitelist
		return null;
	}

	/** @return the faulting user who has the quest active, or null if all good */
	public UserInfo preconditionsCheckAlreadyActive(Model model, Player leader, Collection<UserInfo> users) {
		for (UserInfo user : users) {
			if (QuestCreator.inst().getData().getQuests().getElement(user, model.getId()) != null) {
				return user;
			}
		}
		return null;
	}

	/** @return the faulting user who has too many active quests in the group, or null if all good */
	public UserInfo preconditionsCheckGroupMaxInstances(Model model, Player leader, Collection<UserInfo> users) {
		RegModel reg = QuestCreator.inst().getModuleManager().getModelRegistration(model.getId());
		Group group = reg != null ? QuestCreator.inst().getModuleManager().getGroup(reg.getGroup(leader)) : null;
		int max = group != null ? group.getMaxConcurrent(leader) : -1;
		if (max > 0) {
			for (UserInfo user : users) {
				if (QuestCreator.inst().getData().getQuests().getElements(user, group).size() >= max) {
					return user;
				}
			}
		}
		return null;
	}

	/** @return the faulting user who hasn't completed the previous group quest, or null if all good */
	public QCUser preconditionsCheckGroupPreviousQuest(Model model, Player leader, Collection<QCUser> users) {
		RegModel reg = QuestCreator.inst().getModuleManager().getModelRegistration(model.getId());
		Group group = reg != null ? QuestCreator.inst().getModuleManager().getGroup(reg.getGroup(leader)) : null;
		if (group != null && group.getExecutionOrder(leader)) {
			List<String> groupQuests = group.getQuests(leader);
			int index = groupQuests.indexOf(model.getId());
			for (QCUser user : users) {
				if (index == -1 || (index > 0 && user.getQuestHistorySize(groupQuests.get(index - 1)) == 0)) {
					return user;
				}
			}
		}
		return null;
	}

	/** @return the faulting user who has too many active quests, or null if all good */
	public UserInfo preconditionsCheckMaxUserActive(Model model, Player leader, Collection<UserInfo> users) {
		int maxPerPlayer = QuestCreator.inst().getConfiguration().getInt("max_active_quests_player", 1);
		for (UserInfo user : users) {
			if (QuestCreator.inst().getData().getQuests().getElements(user).size() >= maxPerPlayer) {
				return user;
			}
		}
		return null;
	}

	/** @return the faulting user who has completed the quest too many times, or null if all good */
	public QCUser preconditionsCheckMaxCompletions(Model model, Player leader, Collection<QCUser> users) {
		int max = model.getMaxCompletions(leader);
		for (QCUser user : users) {
			if (max > 0 && user.getQuestHistorySize(model.getId()) >= max) {
				return user;
			}
		}
		return null;
	}

	/** @return the faulting user who has a cooldown for this quest, or null if all good */
	public QCUser preconditionsCheckCooldown(Model model, Player leader, Collection<QCUser> users) {
		for (QCUser user : users) {
			if (!user.isCooldownOver(model.getId())) {
				return user;
			}
		}
		return null;
	}

	/** @return the faulting user who has no remaining tokens, or null if all good */
	public QCUser preconditionsCheckPoolTokens(Model model, Player leader, Collection<QCUser> users) {
		// no pool token
		Pool pool = model.getPool();
		if (pool != null) {
			// not in any time frame period, we can't start
			Pair<TimeFrame, Period> currentTimePeriod = pool.getFirstCurrentPeriod(leader);
			// check users
			for (QCUser user : users) {
				if (currentTimePeriod == null) {
					return user;
				}
				// no data for the current frame period
				PoolData data = user.getPoolData(pool.getId());
				PoolDataFrame frame = data != null ? data.getFrame(currentTimePeriod.getA().getId()) : null;
				if (frame == null || !frame.getLastPeriod().isStartClose(currentTimePeriod.getB())) {
					return user;
				}
				// no tokens remaining
				int tokens = frame.getTokens(model.getId());
				if (tokens <= 0) {
					return user;
				}
			}
		}
		return null;
	}

	public boolean preconditionsCheckStartConditions(Model model, Player leader, Collection<Player> allPlayers, boolean errorMessage) {
		return model.areStartConditionsValid(leader, allPlayers, errorMessage);
	}

	public static enum PreconditionsCheckResult {
		INVALID,
		VALID,
		VALID_FOR_QUEUE;
	}

	public PreconditionsCheckResult preconditionsCheck(Model model, Player leader, Collection<Player> allPlayers, boolean autoStartContext, boolean alreadyQueued, boolean sendError, boolean logError, boolean checkModelHasActivator, boolean checkStartAllowed, boolean checkMaxInstances, boolean checkNoPermission, boolean checkDisallowedWorld, boolean checkAlreadyActive, boolean checkGroupMaxInstances, boolean checkGroupPreviousQuest, boolean checkMaxUserActive, boolean checkMaxCompletions, boolean checkCooldown, boolean checkPoolTokens, boolean checkStartConditions) {
		// checkModel
		if (!preconditionsCheckModel(model, leader)) {
			if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, unknown model");
			if (sendError) QCLocale.MSG_QUESTCREATOR_INVALIDMODEL.send(allPlayers);
			return PreconditionsCheckResult.INVALID;
		}
		// checkModelHasActivator
		if (checkModelHasActivator && !preconditionsCheckModelHasActivator(model, leader)) {
			if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, model has no activator");
			if (sendError) QCLocale.MSG_QUESTCREATOR_INVALIDMODELACTIVATOR.send(allPlayers);
			return PreconditionsCheckResult.INVALID;
		}
		// checkStartAllowed
		if (checkStartAllowed && !preconditionsCheckStartAllowed(model, leader, autoStartContext)) {
			if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, start context isn't allowed");
			if (sendError) QCLocale.MSG_QUESTCREATOR_DISALLOWEDSTARTCONTEXT.send(allPlayers);
			return PreconditionsCheckResult.INVALID;
		}
		// checkMaxInstances
		boolean tooManyInstances = false;
		if (!alreadyQueued && checkMaxInstances && !preconditionsCheckMaxInstances(model, leader)) {
			if (model.getMaxConcurrentInstancesQueue(leader)) {
				tooManyInstances = true;
			} else {
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, max instances reached for this quest");
				if (sendError) QCLocale.MSG_QUESTCREATOR_QUESTMAXINSTANCES.send(allPlayers);
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkNoPermission
		if (checkNoPermission) {
			Player fault = preconditionsCheckNoPermission(model, leader, allPlayers);
			if (fault != null) {
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + fault.getName() + " doesn't have permission");
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_NOPERMISSIONCOOP.send(allPlayers, "{player}", fault.getName());
					} else {
						GLocale.MSG_GENERIC_NOPERMISSION.send(leader, "{plugin}", QuestCreator.inst().getName());
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkDisallowedWorld
		if (checkDisallowedWorld) {
			Player fault = preconditionsCheckDisallowedWorld(model, leader, allPlayers);
			if (fault != null) {
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + fault.getName() + " is in invalid world " + fault.getWorld().getName());
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_DISALLOWEDWORLDCOOP.send(allPlayers, "{player}", fault.getName());
					} else {
						QCLocale.MSG_QUESTCREATOR_DISALLOWEDWORLD.send(leader);
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkAlreadyActive
		List<UserInfo> allUsers = UserInfo.getUsers(allPlayers);
		if (checkAlreadyActive) {
			UserInfo fault = preconditionsCheckAlreadyActive(model, leader, allUsers);
			if (fault != null) {
				Player faultPlayer = fault.toPlayer();
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + (faultPlayer != null ? faultPlayer.getName() : fault.toString()) + " is already following it");
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_QUESTALREADYCOOP.send(allPlayers, "{player}", faultPlayer != null ? faultPlayer.getName() : fault.toString());
					} else {
						QCLocale.MSG_QUESTCREATOR_QUESTALREADY.send(leader);
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkGroupMaxInstances
		if (checkGroupMaxInstances) {
			UserInfo fault = preconditionsCheckGroupMaxInstances(model, leader, allUsers);
			if (fault != null) {
				Player faultPlayer = fault.toPlayer();
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + (faultPlayer != null ? faultPlayer.getName() : fault.toString()) + " has too many active quests from group");
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_QUESTMAXGROUPCOOP.send(allPlayers, "{player}", faultPlayer != null ? faultPlayer.getName() : fault.toString());
					} else {
						QCLocale.MSG_QUESTCREATOR_QUESTMAXGROUP.send(leader);
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkGroupPreviousQuest
		List<QCUser> allQcUsers = new ArrayList<QCUser>();
		for (Player player : allPlayers) {
			allQcUsers.add(QCUser.get(player));
		}
		if (checkGroupPreviousQuest) {
			QCUser fault = preconditionsCheckGroupPreviousQuest(model, leader, allQcUsers);
			if (fault != null) {
				Player faultPlayer = fault.getInfo().toPlayer();
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + (faultPlayer != null ? faultPlayer.getName() : fault.toString()) + " hasn't completed the previous group quest");
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_QUESTPREVIOUSGROUPCOOP.send(allPlayers, "{player}", faultPlayer != null ? faultPlayer.getName() : fault.toString());
					} else {
						QCLocale.MSG_QUESTCREATOR_QUESTPREVIOUSGROUP.send(leader);
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkMaxUserActive
		if (checkMaxUserActive) {
			UserInfo fault = preconditionsCheckMaxUserActive(model, leader, allUsers);
			if (fault != null) {
				Player faultPlayer = fault.toPlayer();
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + (faultPlayer != null ? faultPlayer.getName() : fault.toString()) + " has too many active quests");
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_QUESTMAXCOOP.send(allPlayers, "{player}", faultPlayer != null ? faultPlayer.getName() : fault.toString());
					} else {
						QCLocale.MSG_QUESTCREATOR_QUESTMAX.send(leader);
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkMaxCompletions
		if (checkMaxCompletions) {
			QCUser fault = preconditionsCheckMaxCompletions(model, leader, allQcUsers);
			if (fault != null) {
				Player faultPlayer = fault.getInfo().toPlayer();
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + (faultPlayer != null ? faultPlayer.getName() : fault.toString()) + " has already completed this quest");
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_QUESTALREADYCOMPLETEDCOOP.send(allPlayers, "{player}", faultPlayer != null ? faultPlayer.getName() : fault.toString());
					} else {
						QCLocale.MSG_QUESTCREATOR_QUESTALREADYCOMPLETED.send(leader);
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkCooldown
		if (checkCooldown) {
			QCUser fault = preconditionsCheckCooldown(model, leader, allQcUsers);
			if (fault != null) {
				Player faultPlayer = fault.getInfo().toPlayer();
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + (faultPlayer != null ? faultPlayer.getName() : fault.toString()) + " has a cooldown");
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_QUESTCOOLDOWNCOOP.send(allPlayers, "{player}", faultPlayer != null ? faultPlayer.getName() : fault.toString(), "{time}", Utils.formatDurationMillis(fault.getRemainingCooldown(model.getId())));
					} else {
						QCLocale.MSG_QUESTCREATOR_QUESTCOOLDOWN.send(leader, "{time}", Utils.formatDurationMillis(fault.getRemainingCooldown(model.getId())));
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkPoolTokens
		if (checkPoolTokens) {
			QCUser fault = preconditionsCheckPoolTokens(model, leader, allQcUsers);
			if (fault != null) {
				Player faultPlayer = fault.getInfo().toPlayer();
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, member " + (faultPlayer != null ? faultPlayer.getName() : fault.toString()) + " has no pool token");
				if (sendError) {
					if (allPlayers.size() > 1) {
						QCLocale.MSG_QUESTCREATOR_NOPOOLTOKENCOOP.send(allPlayers, "{player}", faultPlayer != null ? faultPlayer.getName() : fault.toString());
					} else {
						QCLocale.MSG_QUESTCREATOR_NOPOOLTOKEN.send(leader);
					}
				}
				return PreconditionsCheckResult.INVALID;
			}
		}
		// checkStartConditions
		if (checkStartConditions) {
			if (!preconditionsCheckStartConditions(model, leader, allPlayers, sendError)) {
				if (logError) QuestCreator.inst().pluginLog(null, "player " + leader.getName(), null, null, null, "{quest " + model.getId() + "} couldn't start quest, start conditions aren't complete");
				return PreconditionsCheckResult.INVALID;
			}
		}
		// too many instances
		if (tooManyInstances) {
			return PreconditionsCheckResult.VALID_FOR_QUEUE;
		}
		// all good
		return PreconditionsCheckResult.VALID;
	}

	public static enum StartOrAwaitResult {
		INVALID,
		INVALID_PRECONDITIONS,
		AWAITING_PLAYERS,
		AWAITING_QUEUE,
		STARTED;
	}

	public StartOrAwaitResult startOrAwait(Model model, StartCause startCause, Player leader, Collection<Player> allPlayers, boolean autoStartContext, boolean alreadyQueued, boolean sendError, boolean logError, boolean checkModelHasActivator, boolean checkStartAllowed, boolean checkMaxInstances, boolean checkNoPermission, boolean checkDisallowedWorld, boolean checkAlreadyActive, boolean checkGroupMaxInstances, boolean checkGroupPreviousQuest, boolean checkMaxUserActive, boolean checkMaxCompletions, boolean checkCooldown, boolean checkPoolTokens, boolean checkStartConditions) {
		// user is not loaded
		if (!QCUser.areQuestsLoaded(leader)) {
			QuestCreator.inst().pluginLog(null, null, null, null, null, "{USER-LOAD} Player " + leader.getName() + " : tried to start quest " + model.getId() + " but user data isn't loaded yet");
			return StartOrAwaitResult.INVALID;
		}

		// error with min/max players
		Integer max = model.getMaxPlayers(leader), min = model.getMinPlayers(leader);
		if (max == null || min == null || max < min) {
			return StartOrAwaitResult.INVALID;
		}

		// check preconditions
		PreconditionsCheckResult checkResult = preconditionsCheck(model, leader, allPlayers, autoStartContext, alreadyQueued, sendError, logError, checkModelHasActivator, checkStartAllowed, checkMaxInstances, checkNoPermission, checkDisallowedWorld, checkAlreadyActive, checkGroupMaxInstances, checkGroupPreviousQuest, checkMaxUserActive, checkMaxCompletions, checkCooldown, checkPoolTokens, checkStartConditions);

		// invalid
		if (checkResult.equals(PreconditionsCheckResult.INVALID)) {
			return StartOrAwaitResult.INVALID_PRECONDITIONS;
		}

		// queue
		if (checkResult.equals(PreconditionsCheckResult.VALID_FOR_QUEUE)) {
			List<Player> coopPlayers = Utils.asList(allPlayers);
			coopPlayers.remove(leader);
			List<UserInfo> coopUsers = UserInfo.getUsers(coopPlayers);
			QuestAwaitingQueue awaiting = QuestCreator.inst().getData().getQuestQueue().get(model.getId(), new UserInfo(leader), coopUsers);
			if (awaiting == null) {
				awaiting = new QuestAwaitingQueue(UUID.randomUUID(), model.getId(), new UserInfo(leader), coopUsers, startCause, QuestCreator.inst().getData().getQuestQueue().get(model.getId()).size() + 1);
				QuestCreator.inst().getData().getQuestQueue().addQueue(awaiting);
			}
			if (!startCause.equals(StartCause.AUTO_START) && !startCause.equals(StartCause.POOL_START)) {
				QCLocale.MSG_QUESTCREATOR_QUESTQUEUEPLACE.send(allPlayers, "{quest}", model.getName(leader), "{queue_place}", awaiting.getPriority(), "{queue_size}", QuestCreator.inst().getData().getQuestQueue().get(model.getId()).size());
			}
			return StartOrAwaitResult.AWAITING_QUEUE;
		}

		// leave current awaiting quests
		for (Player player : allPlayers) {
			QuestAwaiting awaiting = getAwaitingQuest(player);
			if (awaiting != null) {
				awaiting.leave(player);
			}
		}

		// no coop is needed, instantly start the quest
		if (max <= 1) {
			startQuest(model, startCause, leader, allPlayers, false, autoStartContext, alreadyQueued, sendError, logError, false, false, false, false, false, false, false, false, false, false, false, false, false);
			return StartOrAwaitResult.STARTED;
		}
		// coop
		else {
			// event
			QuestPreStartEvent event = new QuestPreStartEvent(model, startCause, leader, allPlayers);
			Bukkit.getPluginManager().callEvent(event);
			if (event.isCancelled()) {
				return StartOrAwaitResult.INVALID;
			}
			model = event.getModel();

			// init
			QuestAwaiting awaiting = new QuestAwaiting(model, leader, startCause, alreadyQueued);
			awaitingQuests.put(leader, awaiting);

			// auto join coop players
			for (Player coop : allPlayers) {
				if (coop.equals(leader)) continue;
				if (max > 0 && awaiting.getCoopPlayers().size() >= max) {
					break;
				}
				awaiting.join(coop);
			}

			// notify
			String modelName = awaiting.getModel().getName(leader);
			QCLocale.MSG_QUESTCREATOR_COOPNEW.send(leader, "{quest}", modelName);
			if (awaiting.getPlayersCount() >= min) QCLocale.MSG_QUESTCREATOR_COOPCANSTART.send(leader, "{quest}", modelName);

			// success
			return StartOrAwaitResult.AWAITING_PLAYERS;
		}
	}

	public Quest startQuest(QuestAwaiting awaiting, boolean queue, boolean alreadyQueued, boolean sendError, boolean logError, boolean checkModelHasActivator, boolean checkStartAllowed, boolean checkMaxInstances, boolean checkNoPermission, boolean checkDisallowedWorld, boolean checkAlreadyActive, boolean checkGroupMaxInstances, boolean checkGroupPreviousQuest, boolean checkMaxUserActive, boolean checkMaxCompletions, boolean checkCooldown, boolean checkPoolTokens, boolean checkStartConditions) {
		// attempt to start
		Quest started = startQuest(awaiting.getModel(), awaiting.getStartCause(), awaiting.getLeader(), awaiting.getPlayers(), queue, false, alreadyQueued, sendError, logError, checkModelHasActivator, checkStartAllowed, checkMaxInstances, checkNoPermission, checkDisallowedWorld, checkAlreadyActive, checkGroupMaxInstances, checkGroupPreviousQuest, checkMaxUserActive, checkMaxCompletions, checkCooldown, checkPoolTokens, checkStartConditions);
		// unregister the awaiting quest if any
		if (started != null) {
			QuestCreator.inst().getQuestManager().getAwaitingQuests().remove(awaiting.getLeader());
		}
		// return
		return started;
	}

	private Quest startQuest(Model model, StartCause startCause, Player leader, Collection<Player> allPlayers, boolean queue, boolean alreadyQueued, boolean autoStartContext, boolean sendError, boolean logError, boolean checkModelHasActivator, boolean checkStartAllowed, boolean checkMaxInstances, boolean checkNoPermission, boolean checkDisallowedWorld, boolean checkAlreadyActive, boolean checkGroupMaxInstances, boolean checkGroupPreviousQuest, boolean checkMaxUserActive, boolean checkMaxCompletions, boolean checkCooldown, boolean checkPoolTokens, boolean checkStartConditions) {
		// check preconditions that might have changed
		PreconditionsCheckResult checkResult = preconditionsCheck(model, leader, allPlayers, autoStartContext, alreadyQueued, sendError, logError, checkModelHasActivator, checkStartAllowed, checkMaxInstances, checkNoPermission, checkDisallowedWorld, checkAlreadyActive, checkGroupMaxInstances, checkGroupPreviousQuest, checkMaxUserActive, checkMaxCompletions, checkCooldown, checkPoolTokens, checkStartConditions);

		// invalid
		if (checkResult.equals(PreconditionsCheckResult.INVALID)) {
			return null;
		}

		// queue
		if (checkResult.equals(PreconditionsCheckResult.VALID_FOR_QUEUE)) {
			if (queue) {
				List<Player> coopPlayers = Utils.asList(allPlayers);
				coopPlayers.remove(leader);
				List<UserInfo> coopUsers = UserInfo.getUsers(coopPlayers);
				QuestAwaitingQueue awaiting = QuestCreator.inst().getData().getQuestQueue().get(model.getId(), new UserInfo(leader), coopUsers);
				if (awaiting == null) {
					awaiting = new QuestAwaitingQueue(UUID.randomUUID(), model.getId(), new UserInfo(leader), coopUsers, startCause, QuestCreator.inst().getData().getQuestQueue().get(model.getId()).size() + 1);
					QuestCreator.inst().getData().getQuestQueue().addQueue(awaiting);
				}
				if (!startCause.equals(StartCause.AUTO_START) && !startCause.equals(StartCause.POOL_START)) {
					QCLocale.MSG_QUESTCREATOR_QUESTQUEUEPLACE.send(allPlayers, "{quest}", model.getName(leader), "{queue_place}", awaiting.getPriority(), "{queue_size}", QuestCreator.inst().getData().getQuestQueue().get(model.getId()).size());
				}
			}
			return null;
		}

		// event
		QuestStartEvent event = new QuestStartEvent(model, startCause, leader, allPlayers);
		Bukkit.getPluginManager().callEvent(event);
		if (event.isCancelled()) {
			return null;
		}

		// remove players from queue
		QuestCreator.inst().getData().getQuestQueue().removePlayersFromQueues(model.getId(), UserInfo.getUsers(allPlayers));

		// take a token from the pool data and update (ignoring if we don't have frame or period, since it was either checked or the params wanted to ignored it)
		Pool pool = model.getPool();
		if (pool != null) {
			Pair<TimeFrame, Period> currentTimePeriod = pool.getFirstCurrentPeriod(leader);
			if (currentTimePeriod != null) {
				// get users
				List<QCUser> users = new ArrayList<QCUser>();
				for (Player player : allPlayers) {
					users.add(QCUser.get(player));
				}
				// check users
				for (QCUser user : users) {
					PoolData data = user.getPoolData(pool.getId());
					PoolDataFrame frame = data != null ? data.getFrame(currentTimePeriod.getA().getId()) : null;
					if (frame != null && frame.getLastPeriod().isStartClose(currentTimePeriod.getB())) {// has frame and is current
						int tokens = frame.getTokens(model.getId());
						if (tokens > 0) {// has tokens
							frame.setTokens(model.getId(), tokens - 1);
							user.updatePoolData(data.getPoolId(), data);
						}
					}
				}
			}
		}

		// take the start conditions
		model.takeStartConditions(leader, allPlayers);

		// init
		List<Player> coopPlayers = Utils.asList(allPlayers);
		coopPlayers.remove(leader);
		Quest quest = new Quest(model, new UserInfo(leader), UserInfo.getUsers(coopPlayers));

		// log and notify
		QuestCreator.inst().pluginLog(quest, null, null, null, null, "STARTED QUEST");
		if (allPlayers.size() > 1) QCLocale.MSG_QUESTCREATOR_COOPSTART.send(allPlayers, "{quest}", model.getName(leader));

		// stats
		GCore.inst().getData().getStatistics().add(allPlayers.size() == 1 ? "questcreator_quests_started" : "questcreator_coop_quests_started_as_leader", leader.getUniqueId(), 1);
		for (Player pl : allPlayers) {
			if (!pl.equals(leader)) {
				GCore.inst().getData().getStatistics().add("questcreator_coop_quests_started", pl.getUniqueId(), 1);
			}
		}

		// start
		quest.start(startCause);

		// update queue
		QuestCreator.inst().getData().getQuestQueue().startQuestQueue(model.getId());

		// done
		return quest;
	}

	/**
	 * Attempt to start the quests that should be started automatically for the player
	 * @param player the player
	 */
	public void autoStartQuests(Player player) {
		UserInfo info = new UserInfo(player);
		QCUser user = QCUser.get(player);
		// not loaded yet
		if (user == null || !user.loadedQuests()) {
			return;
		}
		// iterate models
		List<String> activeQuestsIds = QuestCreator.inst().getData().getQuests().getModels(info);
		for (RegModel reg : QuestCreator.inst().getModuleManager().getSortedRegistration()) {
			if (reg.getLastData().getLastError() != null) continue;
			// get model and group
			Model model = QuestCreator.inst().getModuleManager().getModel(reg.getId());
			if (model == null) continue;
			String groupId = reg.getGroup(player);
			Group group = null;
			if (groupId != null) {
				group = QuestCreator.inst().getModuleManager().getGroup(groupId);
				if (group == null) {
					continue;
				}
			}
			// in progress
			if (activeQuestsIds.contains(model.getId())) continue;
			// max completions
			Integer max = model.getMaxCompletions(player);
			if (max == null || (max <= 0 ? false : user.getQuestHistorySize(model.getId()) >= max)) {
				continue;
			}
			// unavailable (group)
			if (group != null) {
				List<String> groupQuests = group.getQuests(player);
				// max concurrent reached
				int curr = 0;
				for (Quest qu : QuestCreator.inst().getData().getQuests().getElements(info)) {
					if (groupQuests.contains(qu.getModel().getId())) {
						++curr;
					}
				}
				int maxConcurrent = group.getMaxConcurrent(player);
				if (maxConcurrent > 0 && curr > maxConcurrent) {
					continue;
				}
				// previous quest not done
				if (group.getExecutionOrder(player)) {
					int index = groupQuests.indexOf(model.getId());
					if (index == -1 || (index > 0 && user.getQuestHistorySize(groupQuests.get(index - 1)) == 0)) {
						continue;
					}
				}
			}
			// check activators
			for (String activatorId : reg.getActivators(player)) {
				Activator activator = QuestCreator.inst().getModuleManager().getActivator(activatorId);
				if (activator == null) continue;
				// firstconnect
				if (activator instanceof ActivatorFirstConnect) {
					if (System.currentTimeMillis() - player.getFirstPlayed() <= 90000L) {
						startOrAwait(model, StartCause.AUTO_START, player, Utils.asList(player), true, false, false, false, true, true, true, true, true, true, true, true, true, true, true, true, true);
					}
					break;
				}
				// worldguard region
				else if (activator instanceof ActivatorWGRegion) {
					if (QuestCreator.inst().getIntegrationWorldGuard() != null) {
						ActivatorWGRegion activatorRegion = (ActivatorWGRegion) activator;
						World world = activatorRegion.getWorld(player);
						String region = activatorRegion.getRegion(player);
						if (world != null && region != null && QuestCreator.inst().getIntegrationWorldGuard().isLocInRegion(player.getLocation(), world, region)) {
							startOrAwait(model, StartCause.AUTO_START, player, Utils.asList(player), true, false, false, false, true, true, true, true, true, true, true, true, true, true, true, true, true);
						}
					}
					break;
				}
				// automatic
				else if (activator instanceof ActivatorAuto) {
					startOrAwait(model, StartCause.AUTO_START, player, Utils.asList(player), true, false, false, false, true, true, true, true, true, true, true, true, true, true, true, true, true);
					break;
				}
				// fixed delay
				else if (activator instanceof ActivatorDelay) {
					ActivatorDelay activatorDelay = (ActivatorDelay) activator;
					Integer delay = activatorDelay.getDelay(player);
					if (delay != null) {
						QuestHistoryElement last = user.getLastQuestHistory(model.getId());
						if (last == null || System.currentTimeMillis() - last.getEnded() >= (delay.longValue() * 60L * 1000L)) {
							startOrAwait(model, StartCause.AUTO_START, player, Utils.asList(player), true, false, false, false, true, true, true, true, true, true, true, true, true, true, true, true, true);
						}
					}
					break;
				}
				// daily
				else if (activator instanceof ActivatorDaily) {
					ActivatorDaily activatorDaily = (ActivatorDaily) activator;
					Integer hourOfDay = activatorDaily.getHourOfDay(player);
					if (hourOfDay != null) {
						QuestHistoryElement last = user.getLastQuestHistory(model.getId());
						if (GCore.inst().getCalendarInstance().get(Calendar.HOUR_OF_DAY) == hourOfDay && (last == null || System.currentTimeMillis() - last.getEnded() >= (2L * 60L * 60L * 1000L))) {
							startOrAwait(model, StartCause.AUTO_START, player, Utils.asList(player), true, false, false, false, true, true, true, true, true, true, true, true, true, true, true, true, true);
						}
					}
					break;
				}
			}
		}
	}

	/**
	 * Attempt to start quests for pools
	 * @param player the player
	 */
	public void autoStartPools(Player player) {
		for (Pool pool : QuestCreator.inst().getModuleManager().getPools().values()) {
			pool.attemptProcess(player);
		}
	}

	/**
	 * Attempt to pause the quests of the specified player, where he's the leader
	 * @param player the player
	 */
	public void pauseQuests(Player player) {
		List<Quest> toSave = new ArrayList<Quest>(), toDelete = new ArrayList<Quest>();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElementsLeader(new UserInfo(player))) {
			PauseResult result = quest.pauseQuest();
			if (result.equals(PauseResult.MUST_DELETE)) {
				toDelete.add(quest);
			} else if (result.equals(PauseResult.MUST_SAVE)) {
				toSave.add(quest);
			}
		}
		QuestCreator.inst().getData().getQuests().pushAsync(toSave);
		QuestCreator.inst().getData().getQuests().deleteAsync(toDelete);
	}

	/**
	 * Attempt to resume the paused quests
	 */
	public void resumeQuests() {
		List<Quest> toSave = new ArrayList<Quest>();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {
			if (quest.resumeQuest()) {
				toSave.add(quest);
			}
		}
		if (!toSave.isEmpty()) {
			QuestCreator.inst().getData().getQuests().pushAsync(toSave);
			QuestCreator.inst().success("Resumed " + toSave.size() + Utils.getPluralFor(" paused quest", toSave.size()));
		}
	}

	/**
	 * Attempt to resume the paused quests of the specified player
	 * @param player the player
	 */
	public int resumeQuests(Player player) {
		List<Quest> toSave = new ArrayList<Quest>();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (quest.resumeQuest()) {
				toSave.add(quest);
			}
		}
		QuestCreator.inst().getData().getQuests().pushAsync(toSave);
		return toSave.size();
	}

	/**
	 * Attempt to update the scoreboard for a player (if config option is toggled)
	 */
	public void updateScoreboard(final Player player) {
		if (!player.isOnline()) return;
		new Handler() {
			@Override
			public void execute() {
				// not toggled
				QCUser user = QCUser.get(player);
				if (user == null || !user.isScoreboardToggle()) {
					return;
				}
				// update scoreboard
				if (scoreboards.containsKey(player)) {
					try {
						scoreboards.get(player).update();
					} catch (Throwable ignored) {
						try {
							scoreboards.remove(player).deactivate();
						} catch (Throwable ignored2) {}
					}
				}
				// create scoreboard
				else {
					QCScoreboardHandler handler = new QCScoreboardHandler();
					if (handler.update(player) != null) {// worth it
						if (QuestCreator.inst().getIntegrationFeatherBoard() != null) {
							QuestCreator.inst().getIntegrationFeatherBoard().saveClose(player);
						}
						Scoreboard scoreboard = new SimpleScoreboard(player, QuestCreator.inst(), handler, 200L);
						scoreboard.activate();
						scoreboards.put(player, scoreboard);
					}
				}
			}
		}.runSync();
	}

	/**
	 * Remove the scoreboard for a player if active
	 */
	public void removeScoreboard(final Player player) {
		new Handler() {
			@Override
			public void execute() {
				if (scoreboards.containsKey(player)) {
					scoreboards.remove(player).deactivate();
					if (QuestCreator.inst().getIntegrationFeatherBoard() != null) {
						QuestCreator.inst().getIntegrationFeatherBoard().restore(player);
					}
				}
			}
		}.runSync();
	}

}
