package com.guillaumevdn.questcreator.module.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.versioncompat.Compat;
import com.guillaumevdn.gcore.lib.versioncompat.bossbar.BossBarCompat;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.api.QuestDivergePhysicalEvent;
import com.guillaumevdn.questcreator.api.QuestObjectCompleteEvent;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.ForbiddenActionType;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.model.Branch;
import com.guillaumevdn.questcreator.module.object.DivergencePhysical;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.type.ObjectDiverge;
import com.guillaumevdn.questcreator.module.object.type.ObjectDivergePhysical;
import com.guillaumevdn.questcreator.module.object.type.ObjectGroup;
import com.guillaumevdn.questcreator.module.quest.ActiveBranchObject.Type;
import com.guillaumevdn.questcreator.util.FollowedObjectData;
import com.guillaumevdn.questcreator.util.parseable.container.CPConditions.TakeContext;

/*** Represents an active quest branch and its progress */
public class ActiveBranch {

	// ------------------------------------------------------------
	// Fields and constructor
	// ------------------------------------------------------------

	private UUID questUUID;
	private String branchId;
	private ActiveBranchObject activeObject = null;
	private String latestCheckpointId = null;
	private UserInfo individual;
	private String forIndividual;

	public ActiveBranch(Quest quest, Branch branch) {
		this(quest.getUniqueId(), branch.getId(), null);
	}

	public ActiveBranch(Quest quest, Branch branch, UserInfo individual) {
		this(quest.getUniqueId(), branch.getId(), individual);
	}

	public ActiveBranch(UUID questUUID, String branchId) {
		this(questUUID, branchId, null);
	}

	public ActiveBranch(UUID questUUID, String branchId, UserInfo individual) {
		this.questUUID = questUUID;
		this.branchId = branchId;
		this.individual = individual;
		this.forIndividual = individual == null ? "" : " (for individual " + individual.toStringName() + ")";
	}

	// ------------------------------------------------------------
	// Getters
	// ------------------------------------------------------------

	/*** @return the UUID of the quest */
	public UUID getQuestUUID() {
		return questUUID;
	}

	/**
	 * @return the quest object
	 * @throws QuestError if the quest UUID is invalid
	 */
	public Quest getQuest() {
		Quest quest = QuestCreator.inst().getData().getQuests().getElement(questUUID);
		if (quest == null) {
			throw new QuestError("Could not find quest with uuid " + questUUID + " for active branch " + branchId);
		}
		return quest;
	}

	/*** @return the quest branch id */
	public String getBranchId() {
		return branchId;
	}

	/*** @return the quest branch */
	public Branch getBranch() {
		return getQuest().getValidBranch(branchId);
	}

	/** @return the active object/object group data */
	public ActiveBranchObject getActiveObject() {
		return activeObject;
	}

	/** @return the player for whom this branch is restricted, or null if it's not an individual player branch **/
	public UserInfo getIndividual() {
		return individual;
	}

	/*** @return the latest object checkpoint id, or null if there's none */
	public String getLatestCheckpointId() {
		return latestCheckpointId;
	}

	/**
	 * Set the latest object checkpoint id
	 * @param latestCheckpointId the object id
	 */
	public void setLatestCheckpointId(String latestCheckpointId) {
		this.latestCheckpointId = latestCheckpointId;
	}

	public void setActiveObject(ActiveBranchObject activeObject) {
		this.activeObject = activeObject;
	}

	/** @return the affected online players for the current object */
	public List<Player> getAllowedOnlinePlayers(Quest quest, QObject object, Player parser) {
		return UserInfo.getOnlinePlayers(getAllowedUsers(quest, object, parser));
	}

	/** @return the affected users for the current object */
	public Set<UserInfo> getAllowedUsers(Quest quest, QObject object, Player parser) {
		return individual != null ? Utils.asSet(individual) : quest.getUsers(object.getOnlyForRole(parser));
	}

	// ------------------------------------------------------------
	// Check progress for this branch
	// ------------------------------------------------------------

	/**
	 * @param event the event to check (or null)
	 * @param player the player from the event (or null if none)
	 * @return a result, depending on the branch progress and actions performed
	 */
	public BranchProgressAttemptResult progressAttempt(Event event, Player player, boolean playerChecks, boolean timerCall) {
		// waiting time
		Quest quest = getQuest();
		int wait = activeObject.getWaitingTime();
		if (wait > 0) {
			// not a timer call
			if (!timerCall) return BranchProgressAttemptResult.NONE;
			// still have to wait
			activeObject.setWaitingTime(--wait);
			if (wait > 0) {
				return BranchProgressAttemptResult.NONE;
			}
			// waiting time is over so start object
			startActiveObjects();
		}

		// time limit
		int limit = activeObject.getTimeLimit();
		Player leader = quest.getLeader().toPlayer();
		if (limit > 0) {
			// ensure it's a timer call
			if (timerCall) {
				// limit is passed
				activeObject.setTimeLimit(--limit);
				if (limit == 0) {
					QuestCreator.inst().pluginLog(getQuest(), forIndividual, branchId, activeObject.getObjectId(), null, "Time limit reached 0 for object");
					// has fail goto
					QObject obj = quest.getValidBranchObject(branchId, activeObject.getObjectId());
					Goto failGoto = obj.getTimeLimitFailGoto(leader);
					if (failGoto != null) {
						activeObject.setCustomGoto(failGoto);
						return BranchProgressAttemptResult.COMPLETE;
					}
					// no custom goto, error
					else {
						QuestCreator.inst().error("Couldn't apply time limit fail goto for object " + activeObject.getObjectId() + " of branch " + branchId + forIndividual + " in quest " + quest.getModel().getId() + " (leader " + leader.getName() + ")");
					}
				}
				// notify of time limit
				else if (QuestCreator.inst().getTimeLimitReminderTimes().contains(limit)) {
					// actionbar
					QObject object = quest.getValidBranchObject(branchId, activeObject.getObjectId());
					String actionbar = object.getTimeLimitReminderActionbar(leader);
					if (actionbar != null && !actionbar.isEmpty()) {
						actionbar = Utils.format(actionbar.replace("{time}", Utils.formatDurationSeconds(limit)));
						if (individual != null) {
							Player pl = individual.toPlayer();
							if (pl != null) {
								Compat.INSTANCE.sendActionBar(pl, actionbar);
							}
						} else {
							for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
								Compat.INSTANCE.sendActionBar(pl, actionbar);
							}
						}
					}
					// bossbar
					String bossbar = object.getTimeLimitReminderBossbar(leader);
					if (actionbar != null && !actionbar.isEmpty()) {
						bossbar = Utils.format(bossbar.replace("{time}", Utils.formatDurationSeconds(limit)));
						if (individual != null) {
							Player pl = individual.toPlayer();
							QCUser user = pl == null ? null : QCUser.get(pl);
							if (user != null && user.isBossbarToggle()) {
								BossBarCompat.sendBossbar(Utils.asList(pl), bossbar, 5, 100);
							}
						} else {
							List<Player> players = new ArrayList<>();
							for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
								QCUser user = QCUser.get(pl);
								if (user != null && user.isBossbarToggle()) {
									players.add(pl);
								}
							}
							if (!players.isEmpty()) {
								BossBarCompat.sendBossbar(players, bossbar, 5, 100);
							}
						}
					}
					// title
					String rawTitleSubtitle = object.getTimeLimitReminderTitle(leader);
					if (rawTitleSubtitle != null && !rawTitleSubtitle.isEmpty()) {
						String[] split = rawTitleSubtitle.split(",,");
						String title = Utils.format(split[0].replace("{time}", Utils.formatDurationSeconds(limit)));
						String subtitle = split.length > 1 ? Utils.format(split[1].replace("{time}", Utils.formatDurationSeconds(limit))) : "";
						if (individual != null) {
							Player pl = individual.toPlayer();
							if (pl != null) {
								Compat.INSTANCE.sendTitle(pl, title, subtitle, 20, 100, 20);
							}
						} else {
							for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
								Compat.INSTANCE.sendTitle(pl, title, subtitle, 20, 100, 20);
							}
						}
					}
					// chat
					String chat = object.getTimeLimitReminderChat(leader);
					if (chat != null && !chat.isEmpty()) {
						chat = Utils.format(chat.replace("{time}", Utils.formatDurationSeconds(limit)));
						if (individual != null) {
							Player pl = individual.toPlayer();
							if (pl != null) {
								pl.sendMessage(chat);
							}
						} else {
							for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
								pl.sendMessage(chat);
							}
						}
					}
				}
			}
		}

		// check if it's forbidden
		if (event != null && player != null) {
			ForbiddenActionType forbidden = ForbiddenActionType.getByEventClass(event.getClass());
			if (forbidden != null) {
				if (activeObject.getForbidden().contains(forbidden)) {
					// move
					if (forbidden.equals(ForbiddenActionType.PLAYER_MOVE)) {
						PlayerMoveEvent moveEvent = (PlayerMoveEvent) event;
						if (Utils.distance(moveEvent.getFrom(), moveEvent.getTo()) >= 0.025D) {
							Location loc = moveEvent.getFrom().clone();
							loc.setYaw(player.getLocation().getYaw());
							loc.setPitch(player.getLocation().getPitch());
							player.teleport(loc, TeleportCause.PLUGIN);
						}
					}
					// command
					else if (forbidden.equals(ForbiddenActionType.PLAYER_COMMAND)) {
						PlayerCommandPreprocessEvent commandEvent = (PlayerCommandPreprocessEvent) event;
						String command = commandEvent.getMessage().toLowerCase().trim();
						if (command.charAt(0) == '/') command = command.substring(1);
						if (!(command.startsWith("questcreator") || command.startsWith("qc") || command.startsWith("quest") || command.startsWith("quests"))) {
							commandEvent.setCancelled(true);
						}
					}
					// other
					else if (event instanceof Cancellable) {
						((Cancellable) event).setCancelled(true);
					}
					return BranchProgressAttemptResult.NONE;
				}
			}
		}

		// check current objects
		List<QObject> completed = new ArrayList<QObject>();
		List<QObject> justProgressed = new ArrayList<QObject>();
		List<QObject> justCompleted = new ArrayList<QObject>();
		for (String objectId : activeObject.getObjectsIds()) {
			QObject object = quest.getValidBranchObject(branchId, objectId);
			ObjectProgression progress = activeObject.getObjectProgression().get(objectId);
			// check and progress
			if (progress.isComplete()) {
				completed.add(object);
			} else {
				BranchProgressAttemptResult objectResult = object.progressAttempt(quest, this, progress, event, player, playerChecks);
				if (objectResult.equals(BranchProgressAttemptResult.COMPLETE)) {
					completed.add(object);
					justCompleted.add(object);
					if (object.getType().isPlayerRunObject()) {
						quest.getLastPlayerObject().setA(branchId);
						quest.getLastPlayerObject().setB(objectId);
					}
				} else if (objectResult.equals(BranchProgressAttemptResult.PROGRESS)) {
					justProgressed.add(object);
					if (object.getType().isPlayerRunObject()) {
						quest.getLastPlayerObject().setA(branchId);
						quest.getLastPlayerObject().setB(objectId);
					}
				} else if (object.getType().equals(QObjectType.DIVERGE)) {
					ObjectDiverge objectDiverge = (ObjectDiverge) object;
					if (System.currentTimeMillis() - objectDiverge.getLastSendChoice(getQuest()) >= Utils.getSecondsInMillis(objectDiverge.getRepeatDelay(leader))) {
						objectDiverge.preMessageSound(quest);
						objectDiverge.sendChoices(quest, this);
					}
				}
				if (activeObject.isGroupExecutionOrder()) {
					break;
				}
			}
		}

		// play post sound/message, add newly completed objects to the followed path and call events
		for (QObject object : justCompleted) {
			// post message/sound if it's a regular group
			if (activeObject.getType().equals(Type.GROUP)) {
				object.postMessageSound(quest);
			}
			// data and event
			if (!object.getType().equals(QObjectType.DIVERGE)) quest.getFollowedPath().add(new FollowedObjectData(branchId, object.getId(), null));
			Bukkit.getPluginManager().callEvent(new QuestObjectCompleteEvent(quest, getBranch(), object, player, !Bukkit.isPrimaryThread()));
		}

		// physical choice
		if (activeObject.getType().equals(Type.DIVERGE_PHYSICAL)) {
			// completed an object
			QObject completedObject = !completed.isEmpty() ? completed.get(0) : null;
			if (completedObject != null) {
				// progress
				QObject currentObject = quest.getValidBranchObject(branchId, activeObject.getObjectId());
				ObjectDivergePhysical currentObjectDiverge = Utils.instanceOf(currentObject, ObjectDivergePhysical.class) ? (ObjectDivergePhysical) currentObject : null;
				DivergencePhysical divergence = currentObjectDiverge != null ? currentObjectDiverge.getChoices().getElement(completedObject.getId()) : null;
				if (divergence != null) {
					activeObject.setCustomGoto(divergence.getGoto(quest.getLeader().toPlayer()));
					quest.getFollowedPath().add(new FollowedObjectData(branchId, activeObject.getObjectId(), completedObject.getId()));
					Bukkit.getPluginManager().callEvent(new QuestDivergePhysicalEvent(quest, (ObjectDivergePhysical) currentObject, completedObject, player));
					return BranchProgressAttemptResult.COMPLETE;
				}
			}

			// progressed
			if (!justProgressed.isEmpty() || !justCompleted.isEmpty()) {
				quest.setLastUpdate(System.currentTimeMillis());
				quest.mustSave();
				return BranchProgressAttemptResult.PROGRESS;
			}

			// no progression
			return BranchProgressAttemptResult.NONE;
		}

		// if everything is completed, return complete
		if (completed.size() == activeObject.getObjectsIds().size() || completed.size() >= activeObject.getGroupRequiredObjects()) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// not everything is done
		else {
			// send a message for just completed object if group
			Boolean send = activeObject.getType().equals(Type.GROUP) && quest.getModel().getSendObjectUpdateMessage(quest.getLeader().toPlayer());
			if (send != null && send && !justCompleted.isEmpty()) {
				QObject object = justCompleted.get(0);
				String name = object.getName(quest.getLeader().toPlayer());
				if (name != null) {
					QCLocale.MSG_QUESTCREATOR_OBJECTCOMPLETE.send(quest.getUsers(), "{objective}", name, quest.getMessageReplacers(true, false));
				}
			}
		}

		// progressed
		if (!justProgressed.isEmpty() || !justCompleted.isEmpty()) {
			quest.setLastUpdate(System.currentTimeMillis());
			quest.mustSave();
			return BranchProgressAttemptResult.PROGRESS;
		}

		// nothing changed
		return BranchProgressAttemptResult.NONE;
	}

	/**
	 * Set and initialize new branch object
	 */
	public void initializeActiveObject(String objectId) {
		activeObject = null;
		Quest quest = getQuest();
		Player leader = quest.getLeader().toPlayer();
		// set last update
		quest.setLastUpdate(System.currentTimeMillis());
		quest.mustSave();
		// initialize active object
		QObject object = quest.getValidBranchObject(branchId, objectId);
		// group
		if (object instanceof ObjectGroup) {
			ObjectGroup objectGroup = (ObjectGroup) object;
			// initialize
			this.activeObject = new ActiveBranchObject(objectId, Type.GROUP, objectGroup.getGroupObjects(leader), objectGroup.getExecutionOrder(leader), objectGroup.getObjectsRequired(leader));
		}
		// physical diverge
		else if (object instanceof ObjectDivergePhysical) {
			ObjectDivergePhysical objectDiverge = (ObjectDivergePhysical) object;
			// get objects and choices
			List<String> objectsIds = new ArrayList<String>();
			for (DivergencePhysical divergence : objectDiverge.getChoices().getElements().values()) {
				// player object and valid conditions
				QObject divergenceObject = quest.getValidBranchObject(branchId, divergence.getObject(leader));
				if (divergenceObject.getType().isPlayerRunObject() && divergence.getConditions().isValid(quest, false)) {
					// take conditions and add object
					divergence.getConditions().take(quest, TakeContext.AFTER_COMPLETION);
					objectsIds.add(divergence.getObject(leader));
				}
			}
			// initialize
			this.activeObject = new ActiveBranchObject(objectId, Type.DIVERGE_PHYSICAL, objectsIds, false, 1);
		}
		// fake group
		else {
			// initialize
			this.activeObject = new ActiveBranchObject(objectId, Type.FAKE_SINGLE, Utils.asList(object.getId()), false, 1);
		}
		// initialize progress for objects ; and also find out if we must hide chat
		for (String objId : activeObject.getObjectsIds()) {
			// initialize progression
			QObject obj = quest.getValidBranchObject(branchId, objId);
			ObjectProgression progression = new ObjectProgression(quest, 0D, 1D);
			activeObject.getObjectProgression().put(objId, progression);
			obj.initialize(quest, this, progression);
			// must hide chat
			if (obj.getHideChat(leader)) {
				activeObject.setHideChat(true);
			}
		}
		// initialize forbidden
		List<ForbiddenActionType> forb = object.getForbidden(leader);
		if (forb != null) {
			activeObject.getForbidden().addAll(forb);
		}
		if (!activeObject.getType().equals(Type.FAKE_SINGLE)) {
			Branch branch = quest.getValidBranch(branchId);
			for (String objId : activeObject.getObjectsIds()) {
				forb = branch.getObject(objId).getForbidden(leader);
				if (forb != null) activeObject.getForbidden().addAll(forb);
			}
		}
		// initialize time limit
		Integer timeLimit = object.getTimeLimit(leader);
		if (timeLimit != null && timeLimit > 0) {
			activeObject.setTimeLimit(timeLimit + 1);
			QuestCreator.inst().pluginLog(getQuest(), forIndividual, branchId, activeObject.getObjectId(), null, "Initialized time limit of " + timeLimit + "s for object");
		}
		// initialize waiting time
		Integer wait = object.getWait(leader);
		if (wait != null && wait > 0) {
			activeObject.setWaitingTime(wait + 1);
			QuestCreator.inst().pluginLog(getQuest(), forIndividual, branchId, activeObject.getObjectId(), null, "Initialized waiting time of " + wait + "s for object");
			return;
		}
		// start instantly if no waiting time
		startActiveObjects();
	}

	private void startActiveObjects() {
		Quest quest = getQuest();
		// send message, sound and choices
		for (String objectId : activeObject.getObjectsIds()) {
			QObject object = quest.getValidBranchObject(branchId, objectId);
			object.preMessageSound(quest);
			if (object instanceof ObjectDiverge) {
				((ObjectDiverge) object).sendChoices(quest, this);
			}
		}
		// for group object itself, message and sound
		if (!activeObject.getType().equals(Type.FAKE_SINGLE)) {
			quest.getValidBranchObject(branchId, activeObject.getObjectId()).preMessageSound(quest);
		}
		// last update
		quest.setLastUpdate(System.currentTimeMillis());
	}

}
