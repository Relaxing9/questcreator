package com.guillaumevdn.questcreator.quest;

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
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.api.QuestPreStartEvent;
import com.guillaumevdn.questcreator.data.PoolData;
import com.guillaumevdn.questcreator.data.PoolDataFrame;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.data.Quest.PauseResult;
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
import com.guillaumevdn.questcreator.util.QCScoreboardHandler;
import com.guillaumevdn.questcreator.util.QuestAwaitingQueue;
import com.guillaumevdn.questcreator.util.QuestHistoryElement;

public class QuestManager {

	// base
	private Map<Player, QuestAwaiting> awaitingQuests = new HashMap<Player, QuestAwaiting>();
	private Map<UUID, Location> cameraModeLocations = new HashMap<UUID, Location>();
	private Map<Player, Quest> lastProgressedQuests = new HashMap<Player, Quest>();
	private Map<Player, Scoreboard> scoreboards = new HashMap<Player, Scoreboard>();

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
			String actionbar = quest.getModel().getActionbar(player);
			if (quest.getState().isActive() && actionbar != null && !actionbar.isEmpty()) {
				return quest;
			}
			lastProgressedQuests.remove(player);
		}
		for (Quest q : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			String actionbar = q.getModel().getActionbar(player);
			if (q.getState().isActive() && actionbar != null && !actionbar.isEmpty()) {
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
	 * Check some things such as quest progression
	 * @param event the event to check, if there is any
	 * @return true if any action has been applied due to the event OR if the event made progress to any quest
	 */
	public boolean check(Event event) {
		return check(event, event == null ? null : Utils.getEventActor(event));
	}

	/**
	 * Check some things such as quest progression
	 * @param event the event to check, or null for timer checks
	 * @param mainPlayer the main player of the event (if any), or null
	 * @return true if any action has been applied due to the event OR if the event made progress to any quest
	 */
	public boolean check(Event event, Player mainPlayer) {
		// get actor so we check if he's a member of the quest before checking it, so prevent useless check
		Player actor = event == null ? null : (mainPlayer == null ? Utils.getEventActor(event) : mainPlayer);
		UserInfo actorUser = actor == null ? null : new UserInfo(actor.getUniqueId());

		Quest lastTimer = null;
		for (Quest quest : Utils.asList(QuestCreator.inst().getData().getQuests().getAll().values())) {
			// event check
			if (event != null && actor != null) {
				if (quest.isUser(actorUser)) {
					// player world isn't allowed so don't update
					Model model = quest.getModel();
					Player leader = quest.getLeader().toPlayer();
					if (!model.isWorldAllowed(actor.getWorld().getName(), leader)) {
						continue;
					}
					// check
					Quest.CheckResult result = quest.check(event, actor);
					if (result.isAtLeast(Quest.CheckResult.PROGRESSED)) {
						lastProgressedQuests.put(quest.getLeader().toPlayer(), quest);
						// actionbar and scoreboard
						List<Player> pls = UserInfo.getOnlinePlayers(quest.getUsers());
						quest.sendActionbar(pls);
						for (Player pl : pls) {
							updateScoreboard(pl);
						}
						// success
						return true;
					}
				}
			}
			// timer check
			else {
				// don't return if progressed here because it prevents other quests to progress with timer
				Quest.CheckResult result = quest.check(null, null);
				if (result.isAtLeast(Quest.CheckResult.PROGRESSED)) {
					lastTimer = quest;
					lastProgressedQuests.put(quest.getLeader().toPlayer(), quest);
				}
			}
		}

		// has at least one timer quest updated
		if (lastTimer != null) {
			// actionbar and scoreboard for timer
			List<Player> pls = UserInfo.getOnlinePlayers(lastTimer.getUsers());
			lastTimer.sendActionbar(pls);
			for (Player pl : pls) {
				updateScoreboard(pl);
			}
			// success
			return true;
		}

		// nothing was done
		return false;
	}

	// methods
	public static enum StartStatus {

		ERROR_LOADING("quest model was not loaded successfully", true),
		NO_ACTIVATOR("quest model has no registration or activator", true),
		NO_PERMISSION("missing permission", false),
		DISALLOWED_WORLD("disallowed world", false),
		DISALLOWED_AUTO_START_COOP("auto start isn't allowed for coop quests", false),
		ALREADY_FOLLOWING("already following the quest", false),
		MAX_CONCURRENT_PLAYER("max concurrent quests reached", false),
		MAX_CONCURRENT_MODEL("max concurrent instances reached", false),
		MAX_CONCURRENT_MODEL_QUEUE("max concurrent instances reached, adding in queue", false),
		MAX_CONCURRENT_GROUP("max concurrent group quests reached", false),
		MAX_COMPLETIONS_PLAYER("max completions reached", false),
		COOLDOWN_PLAYER("cooldown not ended", false),
		PREVIOUS_NOT_COMPLETED("previous group quest not completed", false),
		NO_POOL_FRAME("not in any time frame for this model's quest pool", false),
		NO_POOL_FRAME_DATA("no data for this model's quest pool current time frame", false),
		NO_POOL_TOKEN("no remaining tokens for this model's quest pool current time frame", false),
		INVALID_START_CONDITIONS("start conditions aren't complete", false),
		INVALID_MODEL("invalid quest model", false),
		FINE(true, null, false),
		STARTED(true, null, false);

		private String error;
		private boolean valid, playerLog;

		private StartStatus(String error, boolean playerLog) {
			this(false, error, playerLog);
		}

		private StartStatus(boolean valid, String error, boolean playerLog) {
			this.valid = valid;
			this.error = error;
			this.playerLog = playerLog;
		}

		public String getError() {
			return error;
		}

		public boolean isPlayerLog() {
			return playerLog;
		}

		public boolean isValid() {
			return valid;
		}

	}

	public static enum CheckContext {

		STATUS,
		AUTO_START,
		//DEBUG,
		OTHER

	}

	/**
	 * Check if all the preconditions are valid (model validity, follow check, max players/instances, permissions, world, start conditions, etc)
	 * @param model the quest model
	 * @param cause the start cause
	 * @param leader the leader
	 * @param coopPlayers the coop players to add, or null if none
	 * @param forStart if it's to start the quest (so that will log and send error messages for example)
	 * @return a check result, depending on the leader and model state
	 */
	public StartStatus checkPreconditions(Model model, Player leader, Collection<Player> coopPlayers, CheckContext context, boolean forStart, StartCause startCause) {
		// error loading
		if (model.getLastData().getLastError() != null) {
			if (forStart) logQuestStartError(model.getId(), leader, StartStatus.ERROR_LOADING);
			return StartStatus.ERROR_LOADING;
		}

		// no activators/registration
		RegModel reg = QuestCreator.inst().getModuleManager().getModelRegistration(model.getId());
		if (reg != null ? reg.getActivators(leader).isEmpty() : true) {
			if (forStart) logQuestStartError(model.getId(), leader, StartStatus.NO_ACTIVATOR);
			return StartStatus.NO_ACTIVATOR;
		}

		// users
		UserInfo leaderUser = new UserInfo(leader);
		List<UserInfo> coopUsers = new ArrayList<UserInfo>();
		if (coopPlayers != null) {
			for (Player player : coopPlayers) {
				coopUsers.add(new UserInfo(player));
			}
		}

		// already following the quest
		if (QuestCreator.inst().getData().getQuests().getElement(leaderUser, model.getId()) != null) {
			if (forStart) {
				logQuestStartError(model.getId(), leader, StartStatus.ALREADY_FOLLOWING);
				QCLocale.MSG_QUESTCREATOR_QUESTALREADY.send(leader);
			}
			return StartStatus.ALREADY_FOLLOWING;
		}

		// permission
		Perm perm = model.getPermission(leader);
		if (perm != null && !perm.getName().isEmpty() && !perm.has(leader)) {
			if (forStart) {
				logQuestStartError(model.getId(), leader, StartStatus.NO_PERMISSION);
				GLocale.MSG_GENERIC_NOPERMISSION.send(leader, "{plugin}", QuestCreator.inst().getName());
			}
			return StartStatus.NO_PERMISSION;
		}

		// world
		if (!model.isWorldAllowed(leader.getWorld().getName(), leader)) {
			if (forStart) logQuestStartError(model.getId(), leader, StartStatus.DISALLOWED_WORLD);
			return StartStatus.DISALLOWED_WORLD;
		}

		// auto start isn't allowed for coop quests
		Integer max = model.getMaxPlayers(leader);
		if (max != null && context.equals(CheckContext.AUTO_START) && max > 1) {
			if (forStart) logQuestStartError(model.getId(), leader, StartStatus.DISALLOWED_AUTO_START_COOP);
			return StartStatus.DISALLOWED_AUTO_START_COOP;
		}

		// max active quests per leader
		QCUser user = QCUser.get(leader);
		int maxPerPlayer = QuestCreator.inst().getConfiguration().getInt("max_active_quests_player", 1);

		if (!context.equals(CheckContext.AUTO_START) && QuestCreator.inst().getData().getQuests().getElements(leaderUser).size() >= maxPerPlayer) {
			if (forStart) {
				if (!context.equals(CheckContext.AUTO_START)) QCLocale.MSG_QUESTCREATOR_QUESTMAX.send(leader, "{max}", maxPerPlayer, "{plural}", Utils.getPlural(maxPerPlayer));
				logQuestStartError(model.getId(), leader,StartStatus.MAX_CONCURRENT_PLAYER);
			}
			return StartStatus.MAX_CONCURRENT_PLAYER;
		}

		// max completions
		String modelName = model.getName(leader);
		max = model.getMaxCompletions(leader);
		if (max <= 0 ? false : user.getQuestHistorySize(model.getId()) >= max) {
			if (forStart) {
				if (!context.equals(CheckContext.AUTO_START)) QCLocale.MSG_QUESTCREATOR_QUESTALREADYCOMPLETED.send(leader, "{quest}", modelName);
				logQuestStartError(model.getId(), leader, StartStatus.MAX_COMPLETIONS_PLAYER);
			}
			return StartStatus.MAX_COMPLETIONS_PLAYER;
		}

		// cooldown
		if (!user.isCooldownOver(model.getId())) {
			if (forStart) {
				if (!context.equals(CheckContext.AUTO_START)) {
					String time = Utils.formatDurationMillis(user.getRemainingCooldown(model.getId()));
					QCLocale.MSG_QUESTCREATOR_QUESTCOOLDOWN.send(leader, "{quest}", modelName, "{time}", time);
				}
				logQuestStartError(model.getId(), leader, StartStatus.COOLDOWN_PLAYER);
			}
			return StartStatus.COOLDOWN_PLAYER;
		}

		// max instances
		max = model.getMaxConcurrentInstances(leader);
		if (max <= 0 ? false : QuestCreator.inst().getData().getQuests().getElements(model.getId()).size() >= max) {
			if (forStart) {
				if (!context.equals(CheckContext.AUTO_START)) QCLocale.MSG_QUESTCREATOR_QUESTMAXINSTANCES.send(leader);
				// queue
				Boolean queue = model.getMaxConcurrentInstancesQueue(leader);
				if (queue != null && queue) {
					// already in queue
					QuestAwaitingQueue awaiting = QuestCreator.inst().getData().getQuestQueue().get(model.getId(), leaderUser, coopUsers);
					if (awaiting == null) {
						awaiting = new QuestAwaitingQueue(UUID.randomUUID(), model.getId(), leaderUser, coopUsers, startCause, QuestCreator.inst().getData().getQuestQueue().get(model.getId()).size() + 1);
						QuestCreator.inst().getData().getQuestQueue().add(awaiting);
						logQuestStartError(model.getId(), leader, StartStatus.MAX_CONCURRENT_MODEL_QUEUE);
					}
					if (!context.equals(CheckContext.AUTO_START)) QCLocale.MSG_QUESTCREATOR_QUESTQUEUEPLACE.send(awaiting.getAllPlayers(), "{quest}", modelName, "{queue_place}", awaiting.getPriority(), "{queue_size}", QuestCreator.inst().getData().getQuestQueue().get(model.getId()).size());
				} else {
					logQuestStartError(model.getId(), leader, StartStatus.MAX_CONCURRENT_MODEL);
				}
			}
			return StartStatus.MAX_CONCURRENT_MODEL;
		}

		// max instances for group
		Group group = QuestCreator.inst().getModuleManager().getGroup(reg.getGroup(leader));
		max = group != null ? group.getMaxConcurrent(leader) : -1;
		//if (context.equals(CheckContext.DEBUG)) //Bukkit.getLogger().info("[STARTING] " + leader.getName() + ", quest " + model.getId());
		//if (context.equals(CheckContext.DEBUG)) //Bukkit.getLogger().info("[STARTING] group " + group + ", max " + max);
		if (max > 0 && QuestCreator.inst().getData().getQuests().getElements(leaderUser, group).size() >= max) {
			//if (context.equals(CheckContext.DEBUG)) //Bukkit.getLogger().info("[STARTING] -max instances for group, nb " + QuestCreator.inst().getData().getQuests().getElements(leaderUser, group).size());
			if (forStart) {
				if (!context.equals(CheckContext.AUTO_START)) QCLocale.MSG_QUESTCREATOR_QUESTMAXINSTANCES.send(leader, "{max}", max, "{plural}", Utils.getPlural(max));
				logQuestStartError(model.getId(), leader, StartStatus.MAX_CONCURRENT_GROUP);
			}
			return StartStatus.MAX_CONCURRENT_GROUP;
		}

		// requires previous quest
		//if (context.equals(CheckContext.DEBUG)) //Bukkit.getLogger().info("[STARTING] executionorder " + (group == null ? null : group.getExecutionOrder(leader)));
		if (group != null && group.getExecutionOrder(leader)) {
			List<String> groupQuests = group.getQuests(leader);
			int index = groupQuests.indexOf(model.getId());
			//if (context.equals(CheckContext.DEBUG)) //Bukkit.getLogger().info("[STARTING] -quests " + groupQuests + ", index " + index);
			if (index == -1 || (index > 0 && user.getQuestHistorySize(groupQuests.get(index - 1)) == 0)) {
				if (forStart) logQuestStartError(model.getId(), leader, StartStatus.PREVIOUS_NOT_COMPLETED);
				//if (context.equals(CheckContext.DEBUG)) //Bukkit.getLogger().info("[STARTING] -history size " + user.getQuestHistorySize(groupQuests.get(index - 1)));
				return StartStatus.PREVIOUS_NOT_COMPLETED;
			}
		}

		// no pool token
		Pool pool = model.getPool();
		if (pool != null) {
			// not in any time frame period, we can't start
			Pair<TimeFrame, Period> currentTimePeriod = pool.getFirstCurrentPeriod(leader);
			if (currentTimePeriod == null) {
				if (forStart) logQuestStartError(model.getId(), leader, StartStatus.NO_POOL_TOKEN);
				return StartStatus.NO_POOL_TOKEN;
			}
			// no data for the current frame period
			PoolData data = user.getPoolData(pool.getId());
			PoolDataFrame frame = data != null ? data.getFrame(currentTimePeriod.getA().getId()) : null;
			if (frame == null || !frame.getLastPeriod().isStartClose(currentTimePeriod.getB())) {
				if (forStart) logQuestStartError(model.getId(), leader, StartStatus.NO_POOL_FRAME_DATA);
				return StartStatus.NO_POOL_FRAME_DATA;
			}
			// no tokens remaining
			int tokens = frame.getTokens(model.getId());
			if (tokens <= 0) {
				if (forStart) logQuestStartError(model.getId(), leader, StartStatus.NO_POOL_TOKEN);
				return StartStatus.NO_POOL_TOKEN;
			}
		}

		// start conditions
		List<Player> allPlayers = Utils.asList(leader);
		if (coopPlayers != null) {
			allPlayers.addAll(coopPlayers);
		}
		if (!model.areStartConditionsValid(leader, allPlayers, forStart)) {
			if (forStart) logQuestStartError(model.getId(), leader, StartStatus.INVALID_START_CONDITIONS);
			return StartStatus.INVALID_START_CONDITIONS;
		}

		// everything seems good
		return StartStatus.FINE;
	}

	/**
	 * Attempt to put a quest in an awaiting state
	 * @param model the quest model
	 * @param cause the start cause
	 * @param leader the leader
	 * @param coopPlayers the coop players to add, or null if none
	 * @return a result depending on the call
	 */
	public StartStatus attemptQuestAwaiting(Model model, StartCause cause, Player leader, Collection<Player> coopPlayers) {
		// invalid model
		if (model == null) {
			logQuestStartError("null", leader, StartStatus.INVALID_MODEL);
			return StartStatus.INVALID_MODEL;
		}

		// preconditions
		StartStatus result = checkPreconditions(model, leader, coopPlayers, CheckContext.OTHER, true, cause);
		if (!result.isValid()) {
			return result;
		}

		// start
		startAwaitingQuest(model, cause, leader, coopPlayers);
		return StartStatus.STARTED;
	}

	/**
	 * Attempt to put a quest in an awaiting state, but don't check the preconditions and start conditions
	 * @param model the quest model
	 * @param cause the start cause
	 * @param leader the leader
	 * @param coopPlayers the coop players to add, or null if none
	 */
	public void startAwaitingQuest(Model model, StartCause cause, Player leader, Collection<Player> coopPlayers) {
		// event
		QuestPreStartEvent event = new QuestPreStartEvent(model, cause, leader, coopPlayers);
		Bukkit.getPluginManager().callEvent(event);
		if (event.isCancelled()) {
			return;
		}
		model = event.getModel();

		// log
		QuestCreator.inst().debug("Starting quest " + model.getId() + " for leader " + leader.getName() + (coopPlayers != null && !coopPlayers.isEmpty() ? " and " + coopPlayers.size() + " coop player" + Utils.getPlural(coopPlayers.size()): "") + " (" + cause.toString() + ")");

		// leave current awaiting quest
		QuestAwaiting awaiting = getAwaitingQuest(leader);
		if (awaiting != null) {
			awaiting.leave(leader);
		}

		// init
		awaiting = new QuestAwaiting(model, leader, cause);

		// no coop
		Integer max = model.getMaxPlayers(leader), min = model.getMinPlayers(leader);
		if (max == null || min == null) return;
		if (max <= 1) {
			awaiting.start(false);
		}
		// coop
		else {
			awaitingQuests.put(leader, awaiting);

			// auto join coop players
			if (coopPlayers != null) {
				for (Player coop : coopPlayers) {
					if (max > 0 && awaiting.getCoopPlayers().size() >= max) {
						break;
					}
					awaiting.join(coop);
				}
			}

			String modelName = awaiting.getModel().getName(leader);
			QCLocale.MSG_QUESTCREATOR_COOPNEW.send(leader, "{quest}", modelName);
			if (awaiting.getPlayersCount() >= min) QCLocale.MSG_QUESTCREATOR_COOPCANSTART.send(leader, "{quest}", modelName);
		}
	}

	private void logQuestStartError(String modelId, Player leader, StartStatus reason) {
		Model model = QuestCreator.inst().getModuleManager().getModel(modelId);
		String modelError = model != null ? model.getLastData().getLastError() : null;
		// console log
		QuestCreator.inst().advancedDebug("Could not start quest " + modelId + " for leader " + leader.getName() + " : " + reason.getError()
		+ (modelError != null ? ". Model loading error : " + modelError : "."));
		// player log
		if (QCPerm.QUESTCREATOR_COMMAND_EDIT.has(leader) || QCPerm.QUESTCREATOR_ADMIN.has(leader)) {
			QuestCreator.inst().messageError(leader, "Could not start quest " + modelId + " : " + reason.getError()
			+ (modelError != null ? ". Model loading error : \"" + modelError + "\"." : "."));
		} else if (reason.isPlayerLog()) {
			QuestCreator.inst().messageError(leader, "Couldn't start quest : " + reason.getError() + ". Please contact a staff member.");
		}
	}

	/**
	 * Attempt to start the quests that should be started automatically for the player
	 * @param player the player
	 */
	public void autoStartQuests(Player player) {
		UserInfo info = new UserInfo(player);
		QCUser user = QCUser.get(player);
		List<String> activeQuestsIds = QuestCreator.inst().getData().getQuests().getModels(info);
		// iterate models
		for (RegModel reg : QuestCreator.inst().getModuleManager().getModelRegistration().values()) {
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
				// check activators
				for (String activatorId : reg.getActivators(player)) {
					Activator activator = QuestCreator.inst().getModuleManager().getActivator(activatorId);
					if (activator == null) continue;
					// firstconnect
					if (activator instanceof ActivatorFirstConnect) {
						if (System.currentTimeMillis() - player.getFirstPlayed() <= 90000L) {
							attemptQuestAwaiting(model, StartCause.AUTO_START, player, null);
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
								attemptQuestAwaiting(model, StartCause.AUTO_START, player, null);
							}
						}
						break;
					}
					// automatic
					else if (activator instanceof ActivatorAuto) {
						attemptQuestAwaiting(model, StartCause.AUTO_START, player, null);
						break;
					}
					// fixed delay
					else if (activator instanceof ActivatorDelay) {
						ActivatorDelay activatorDelay = (ActivatorDelay) activator;
						Integer delay = activatorDelay.getDelay(player);
						if (delay != null) {
							QuestHistoryElement last = user.getLastQuestHistory(model.getId());
							if (last == null || System.currentTimeMillis() - last.getEnded() >= (delay.longValue() * 60L * 1000L)) {
								attemptQuestAwaiting(model, StartCause.AUTO_START, player, null);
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
								attemptQuestAwaiting(model, StartCause.AUTO_START, player, null);
							}
						}
						break;
					}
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
	public void resumeQuests(Player player) {
		List<Quest> toSave = new ArrayList<Quest>();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (quest.resumeQuest()) {
				toSave.add(quest);
			}
		}
		QuestCreator.inst().getData().getQuests().pushAsync(toSave);
		if (!toSave.isEmpty()) {
			QuestCreator.inst().success("Resumed " + toSave.size() + Utils.getPluralFor(" paused quest", toSave.size()));
		}
	}

	/**
	 * Attempt to update the scoreboard for a player (if config option is toggled)
	 */
	public void updateScoreboard(final Player player) {
		new Handler() {
			@Override
			public void execute() {
				// not toggled
				if (!QCUser.get(player).isScoreboardToggle()) {
					return;
				}
				// update scoreboard
				if (scoreboards.containsKey(player)) {
					scoreboards.get(player).update();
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
