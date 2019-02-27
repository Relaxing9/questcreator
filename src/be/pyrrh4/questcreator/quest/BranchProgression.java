package be.pyrrh4.questcreator.quest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.api.QuestBranchCompleteEvent;
import be.pyrrh4.questcreator.api.QuestObjectCompleteEvent;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.Branch;
import be.pyrrh4.questcreator.model.ForbiddenActionType;
import be.pyrrh4.questcreator.model.object.QObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.type.ObjectDiverge;
import be.pyrrh4.questcreator.model.object.type.ObjectGroup;
import be.pyrrh4.questcreator.util.FollowedObjectData;

/**
 * Represents an active quest branch and its progress
 */
public class BranchProgression {

	// ------------------------------------------------------------
	// Fields and constructor
	// ------------------------------------------------------------

	private UUID questUUID;
	private String branchId;
	private String currentObjectId;
	private transient ObjectGroup currentObjects = null;
	private transient boolean currentObjectsFakeGroup = false;
	private Map<String, ObjectProgression> objectProgression = new HashMap<String, ObjectProgression>();
	private List<ForbiddenActionType> currentForbidden = new ArrayList<ForbiddenActionType>();
	private long waitingTimeEnd = 0L;
	private String latestCheckpointId = null;
	private boolean ended = false;

	public BranchProgression(Quest quest, Branch branch) {
		this.questUUID = quest.getUniqueId();
		this.branchId = branch.getId();
		this.currentObjectId = branch.getStartsAt(quest.getLeader().getPlayer());
	}

	// ------------------------------------------------------------
	// Getters
	// ------------------------------------------------------------

	/**
	 * @return the UUID of the quest
	 */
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

	/**
	 * @return the quest branch id
	 */
	public String getBranchId() {
		return branchId;
	}

	/**
	 * @return the quest branch
	 */
	public Branch getBranch() {
		return getQuest().getValidBranch(branchId);
	}

	/**
	 * @return the current quest bject id
	 */
	public String getCurrentObjectId() {
		return currentObjectId;
	}

	/**
	 * @return the waiting time end (epoch)
	 */
	public long getWaitingTimeEnd() {
		return waitingTimeEnd;
	}

	/**
	 * Set the waiting time end
	 * @param waitingTimeEnd the end in millis (epoch)
	 */
	public void setWaitingTimeEnd(long waitingTimeEnd) {
		this.waitingTimeEnd = waitingTimeEnd;
	}

	/**
	 * @return true if the branch is ended
	 */
	public boolean isEnded() {
		return ended;
	}

	/**
	 * @return the latest object checkpoint id, or null if there's none
	 */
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

	/**
	 * End the branch
	 */
	public void end() {
		if (!ended) {
			this.ended = true;
			Bukkit.getPluginManager().callEvent(new QuestBranchCompleteEvent(getQuest(), getBranch()));
			QuestCreator.inst().advancedDebug("Ended branch " + getBranchId() + " in quest " + getQuest().getModel().getId() + " (leader " + getQuest().getLeader().getOfflinePlayer().getName() + ")");
		}
	}

	public void setCurrentObjectId(String currentObjectId) {
		this.currentObjectId = currentObjectId;
		this.currentObjects = null;
		this.objectProgression.clear();
	}

	/**
	 * @return the current forbidden actions types
	 */
	public List<ForbiddenActionType> getCurrentForbidden() {
		return currentForbidden;
	}

	/**
	 * @param objectId the quest object id
	 * @return the object progression for the specified object, or null if the object is not running
	 */
	public ObjectProgression getObjectProgression(String objectId) {
		return objectProgression.get(objectId);
	}

	// ------------------------------------------------------------
	// Check progress for this branch
	// ------------------------------------------------------------

	/**
	 * @param event the event to check (or null)
	 * @param player the player from the event (or null if null event)
	 * @return a result, depending on the branch progress and actions performed
	 */
	public QObject.CallResult check(Event event, Player player) {
		// ended
		if (ended) {
			return QObject.CallResult.COMPLETE;
		}

		// waiting time
		Quest quest = getQuest();
		if (waitingTimeEnd > 0L) {
			// still have to wait
			if (System.currentTimeMillis() < waitingTimeEnd) {
				return QObject.CallResult.NONE;
			}
			// waiting time is over so start object
			waitingTimeEnd = 0L;
			startCurrentObjects();
		}

		// check if it's forbidden
		if (event != null && player != null) {
			ForbiddenActionType forbidden = ForbiddenActionType.getByEventClass(event.getClass());
			if (forbidden != null) {
				if (currentForbidden.contains(forbidden)) {
					// move
					if (forbidden.equals(ForbiddenActionType.PLAYER_MOVE)) {
						PlayerMoveEvent moveEvent = (PlayerMoveEvent) event;
						if (Utils.distance(moveEvent.getFrom(), moveEvent.getTo()) > 0.1D) {
							player.teleport(moveEvent.getFrom(), TeleportCause.PLUGIN);
						}
					}
					// other
					else if (event instanceof Cancellable) {
						((Cancellable) event).setCancelled(true);
					}
					return QObject.CallResult.NONE;
				}
			}
		}

		// check current objects
		int completed = 0, justProgressed = 0;
		List<QObject> justCompleted = new ArrayList<QObject>();

		Player leader = quest.getLeader().getPlayer();
		List<String> groupObjects = getCurrentObjects().getGroupObjects(leader);
		for (String objectId : groupObjects) {
			QObject object = quest.getValidBranchObject(branchId, objectId);
			ObjectProgression progress = objectProgression.get(objectId);
			// check and progress
			if (progress.isComplete()) {
				completed++;
			} else {
				QObject.CallResult objectResult = object.progress(quest, this, progress, event, player);
				if (objectResult.equals(QObject.CallResult.COMPLETE)) {
					completed++;
					justCompleted.add(object);
					if (object.getType().isPlayerRunObject()) {
						quest.getLastPlayerObject().setA(branchId);
						quest.getLastPlayerObject().setB(objectId);
					}
				} else if (objectResult.equals(QObject.CallResult.PROGRESS)) {
					justProgressed++;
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
				if (getCurrentObjects().getExecutionOrder(leader)) {
					break;
				}
			}
		}

		// play post sound/message, add newly completed objects to the followed path and call events
		for (QObject object : justCompleted) {
			// post message/sound if there's more than one object
			if (groupObjects.size() > 1) {
				object.postMessageSound(quest);
			}
			// data and event
			if (!object.getType().equals(QObjectType.DIVERGE)) quest.getFollowedPath().add(new FollowedObjectData(branchId, object.getId(), null));
			Bukkit.getPluginManager().callEvent(new QuestObjectCompleteEvent(quest, getBranch(), object));
		}

		// if group is a SINGLE group and one is completed, return complete
		ObjectGroup.Type groupType = getCurrentObjects().getGroupType(leader);
		if (groupType.equals(ObjectGroup.Type.SINGLE_OBJECT) && completed != 0) {
			return QObject.CallResult.COMPLETE;
		}

		// if group is a ALL group
		if (groupType.equals(ObjectGroup.Type.ALL_OBJECTS)) {
			// if everything is completed, return complete
			if (completed == groupObjects.size()) {
				return QObject.CallResult.COMPLETE;
			}
			// not everything is done
			else {
				// send a message for just completed object
				Boolean send = quest.getModel().getSendObjectUpdateMessage(quest.getLeader().getPlayer());
				if (send != null && send && !justCompleted.isEmpty()) {
					QObject object = justCompleted.get(0);
					String name = object.getName(quest.getLeader().getPlayer());
					if (name != null) {
						QCLocale.MSG_QUESTCREATOR_OBJECTCOMPLETE.send(quest.getUsers(), "{objective}", name, quest.getMessageReplacers(true, false));
					}
				}
			}
		}

		// progressed
		if (justProgressed > 0 || !justCompleted.isEmpty()) {
			quest.setLastUpdate(System.currentTimeMillis());
			quest.mustSave();
			return QObject.CallResult.PROGRESS;
		}

		// nothing changed
		return QObject.CallResult.NONE;
	}

	// ------------------------------------------------------------
	// Current objects
	// ------------------------------------------------------------

	/**
	 * @return an object group containing the running objects
	 */
	public ObjectGroup getCurrentObjects() {
		if (currentObjects == null) {
			initializeCurrentObjects(false);
		}
		return currentObjects;
	}

	/**
	 * Initialize current objects in a group if wasn't initialized yet
	 * @param wasPaused true if this is called from a resume method
	 */
	public void initializeCurrentObjects(boolean wasPaused) {
		if (currentObjects == null || !Utils.equals(currentObjectId, currentObjects.getId())) {
			Quest quest = getQuest();
			// last update
			quest.setLastUpdate(System.currentTimeMillis());
			quest.mustSave();
			// initialize current object
			QObject actualObject = quest.getValidBranchObject(branchId, currentObjectId);
			if (actualObject instanceof ObjectGroup) {
				this.currentObjectsFakeGroup = false;
				this.currentObjects = (ObjectGroup) actualObject;
			} else {
				this.currentObjectsFakeGroup = true;
				this.currentObjects = new ObjectGroup(actualObject.loadParent(), currentObjectId);
				currentObjects.getSetting("group_type", SettingEnum.class).setValue(ObjectGroup.Type.SINGLE_OBJECT.name());
				// copy settings
				currentObjects.getSetting("group_objects", SettingStringList.class).setValue(Utils.asList(actualObject.getId()));
				actualObject.copySettings(currentObjects);
			}
			// initialize progress for current objects
			Player leader = quest.getLeader().getPlayer();
			List<String> groupObjects = getCurrentObjects().getGroupObjects(leader);
			for (String objectId : groupObjects) {
				if (!objectProgression.containsKey(objectId)) {
					QObject object = quest.getValidBranchObject(branchId, objectId);
					ObjectProgression progress = new ObjectProgression(quest, 0D, 1D);
					objectProgression.put(objectId, progress);
					object.initialize(quest, this, progress);
				}
			}
			// remove progress for non-running objects
			for (String objectId : Utils.asList(objectProgression.keySet())) {
				if (!groupObjects.contains(objectId)) {
					objectProgression.remove(objectId);
				}
			}
			// initialize forbidden
			currentForbidden.clear();
			List<ForbiddenActionType> forb = getCurrentObjects().getForbidden(leader);
			if (forb != null) currentForbidden.addAll(forb);
			// group objects
			if (!currentObjectsFakeGroup) {
				Branch branch = quest.getValidBranch(branchId);
				for (String objectId : groupObjects) {
					forb = branch.getObject(objectId).getForbidden(leader);
					if (forb != null) currentForbidden.addAll(forb);
				}
			}
			// waiting time
			Integer wait = getCurrentObjects().getWait(leader);
			if (!wasPaused && wait != null && wait > 0) {
				this.waitingTimeEnd = System.currentTimeMillis() + Utils.getSecondsInMillis(wait);
				return;
			}
			// start
			if (!wasPaused) {
				startCurrentObjects();
			}
		}
	}

	private void startCurrentObjects() {
		Quest quest = getQuest();
		// for current objects
		Player leader = quest.getLeader().getPlayer();
		List<String> groupObjects = getCurrentObjects().getGroupObjects(leader);
		for (String objectId : groupObjects) {
			QObject object = quest.getValidBranchObject(branchId, objectId);
			// message and sound
			object.preMessageSound(quest);
			// choices
			if (object instanceof ObjectDiverge) {
				((ObjectDiverge) object).sendChoices(quest, this);
			}
		}
		// for group object itself, message and sound
		if (!currentObjectsFakeGroup) {
			getCurrentObjects().preMessageSound(quest);
		}
		// last update
		quest.setLastUpdate(System.currentTimeMillis());
	}

}
