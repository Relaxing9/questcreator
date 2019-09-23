package com.guillaumevdn.questcreator.module.quest;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.MaterialData;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.StatisticsBoard;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataElement;
import com.guillaumevdn.gcore.lib.data.mysql.Query;
import com.guillaumevdn.gcore.lib.messenger.Replacer;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.placeholder.PlaceholderParser;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.ServerVersion;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.Wrapper;
import com.guillaumevdn.gcore.lib.versioncompat.Compat;
import com.guillaumevdn.gcore.lib.versioncompat.bossbar.BossBarCompat;
import com.guillaumevdn.gcore.libs.de.tr7zw.itemnbtapi.NBTEntity;
import com.guillaumevdn.gcore.libs.de.tr7zw.itemnbtapi.NBTItem;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.api.QuestStopEvent;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.data.QuestBoard;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.Cooldown;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.QuestSaving;
import com.guillaumevdn.questcreator.module.QuestState;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.model.Branch;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.object.DistanceObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.module.object.type.ObjectDiverge;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerCheckpointCreate;
import com.guillaumevdn.questcreator.util.FollowedObjectData;
import com.guillaumevdn.questcreator.util.QCUtils;
import com.guillaumevdn.questcreator.util.QuestHistoryElement;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

/**
 * Represents an active quest
 */
public class Quest extends DataElement {

	// ------------------------------------------------------------
	// Fields and constructor
	// ------------------------------------------------------------

	// settings
	private UUID uuid;
	private String modelId;
	private QuestState state = QuestState.RUNNING;
	private long started = -1L, lastUpdate = -1L, ended = -1L, pauseTime = 0L;
	private StartCause startCause = null;
	private StopCause stopCause = null;
	private Map<UserInfo, QuestUserRole> users = new HashMap<>();

	// branches and objects
	private Map<String, ActiveBranch> currentBranches = new HashMap<>();
	private Map<UserInfo, Map<String, ActiveBranch>> currentIndividualBranches = new HashMap<>();
	private List<FollowedObjectData> followedPath = new ArrayList<>();
	private Pair<String, String> lastPlayerObject = new Pair<>(null, null);
	private boolean cameraMode = false;

	// items and mobs
	private List<String> items = new ArrayList<String>();
	private List<UUID> mobs = new ArrayList<UUID>();

	// transient
	private transient Model model = null;
	private transient boolean mustSave = false;

	// base
	public Quest(UUID questUUID) {
		this.uuid = questUUID;
	}

	public Quest(Model model, UserInfo leader, List<UserInfo> coopPlayers) {
		this.model = model;
		this.modelId = model.getId();
		this.uuid = UUID.randomUUID();
		this.users.put(leader, QuestUserRole.LEADER);
		if (coopPlayers != null) {
			for (UserInfo coop : coopPlayers) {
				this.users.put(coop, QuestUserRole.PLAYER);
			}
		}
	}

	// equals
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((uuid == null) ? 0 : uuid.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Quest other = (Quest) obj;
		if (uuid == null) {
			if (other.uuid != null)
				return false;
		} else if (!uuid.equals(other.uuid))
			return false;
		return true;
	}

	// get
	/**
	 * @return the quest unique id
	 */
	public UUID getUniqueId() {
		return uuid;
	}

	/**
	 * @return the quest model
	 * @throws QuestError if the model doesn't exist anymore, and stops the quest
	 */
	public Model getModel() throws QuestError {
		if (model == null) {
			this.model = QuestCreator.inst().getModuleManager().getModel(modelId);
		}
		if (model == null && !stopping) {
			stop(StopCause.INVALID_MODEL, false, false, false);
			throw new QuestError("Could not find model " + modelId + ", stopped quest.");
		}
		return model;
	}

	/**
	 * @return the quest model id (please use {@link #getModel()} in most cases though)
	 */
	public String getModelId() {
		return modelId;
	}

	/**
	 * @return the current quest state
	 */
	public QuestState getState() {
		return state;
	}

	/**
	 * @return when the quest started (epoch)
	 */
	public long getStarted() {
		return started;
	}

	/**
	 * @return when an action was last applied in the quest (epoch)
	 */
	public long getLastUpdate() {
		return lastUpdate;
	}

	/**
	 * @param lastUpdate when an action was last applied in the quest (epoch)
	 */
	public void setLastUpdate(long lastUpdate) {
		this.lastUpdate = lastUpdate;
	}

	/**
	 * @return when the quest stopped (epoch)
	 */
	public long getEnded() {
		return ended;
	}

	/**
	 * @return the amount of milliseconds the quest was stopped for (doesn't count the current pause if paused, see <code>getLastUpdate</code>)
	 */
	public long getPauseTime() {
		return pauseTime;
	}

	/**
	 * @param pauseTime the new amount of millis seconds the quest was stopped for
	 */
	public void setPauseTime(long pauseTime) {
		this.pauseTime = pauseTime;
	}

	/**
	 * @return the amount of milliseconds the quest was up for (without pauses ; doesn't count the current pause if paused, see <code>getLastUpdate</code>)
	 */
	public long getTotalUptime() {
		return state.equals(QuestState.ENDED) ? ended - started - pauseTime : System.currentTimeMillis() - started - pauseTime;
	}

	/**
	 * @return the quest start cause
	 */
	public StartCause getStartCause() {
		return startCause;
	}

	/**
	 * @return the quest stop cause
	 */
	public StopCause getStopCause() {
		return stopCause;
	}

	/**
	 * @return true if the quest will be saved during the next quest save task call
	 */
	public void mustSave() {
		this.mustSave = true;
	}

	/** @return the followed path */
	public List<FollowedObjectData> getFollowedPath() {
		return followedPath;
	}

	/** @return a pair containing the last progressed object (branch id, object id), or a pair containing null values if none */
	public Pair<String, String> getLastPlayerObject() {
		if (lastPlayerObject == null) {
			lastPlayerObject = new Pair<String, String>(null, null);
			mustSave();
		} else if (!currentBranches.containsKey(lastPlayerObject.getA())) {
			lastPlayerObject = new Pair<String, String>(null, null);
			mustSave();
		}
		return lastPlayerObject;
	}

	/** @return a pair containing the active object (branch, object), or null if none */
	public Pair<ActiveBranch, QObject> getActivePlayerObject() {
		Player leader = getLeader().toPlayer();
		// last progressed
		Pair<String, String> last = getLastPlayerObject();
		if (last.getA() != null && last.getB() != null) {
			ActiveBranch branch = getCurrentBranch(last.getA());
			QObject object = getValidBranchObject(branch.getBranchId(), last.getB());
			ObjectProgression progress = branch.getActiveObject().getObjectProgression().get(object.getId());
			if (progress != null && !progress.isComplete()) {
				return new Pair<ActiveBranch, QObject>(branch, object);
			}
		}
		// new
		for (ActiveBranch branch : currentBranches.values()) {
			for (String objectId : branch.getActiveObject().getObjectsIds()) {
				if (!branch.getActiveObject().getObjectProgression().get(objectId).isComplete()) {
					QObject object = getValidBranchObject(branch.getBranchId(), objectId);
					if (object.getProgressName(leader) != null && object.getType().showActionbar()) {
						return new Pair<ActiveBranch, QObject>(branch, object);
					}
				}
			}
		}
		// new, but secret
		for (ActiveBranch branch : currentBranches.values()) {
			for (String objectId : branch.getActiveObject().getObjectsIds()) {
				if (!branch.getActiveObject().getObjectProgression().get(objectId).isComplete()) {
					QObject object = getValidBranchObject(branch.getBranchId(), objectId);
					if (object.getType().showActionbar()) {
						return new Pair<ActiveBranch, QObject>(branch, object);
					}
				}
			}
		}
		return null;
	}

	/**
	 * @param true if the camera mode is enabled
	 */
	public boolean isCameraMode() {
		return cameraMode;
	}

	/**
	 * Toggle the camera mode
	 */
	public void setCameraMode(boolean cameraMode) {
		this.cameraMode = cameraMode;
		for (Player pl : UserInfo.getOnlinePlayers(users.keySet())) {
			// update fly settings
			pl.setAllowFlight(pl.getGameMode().equals(GameMode.CREATIVE) ? true : cameraMode);
			pl.setFlying(cameraMode);
			// show and speed
			if (cameraMode) {
				Utils.hideFromAll(pl);
				pl.setFlySpeed(0.005F);
				pl.setWalkSpeed(0.005F);
			} else {
				Utils.showToAll(pl);
				Utils.resetFlySpeed(pl);
				Utils.resetWalkSpeed(pl);
			}
		}
	}

	/**
	 * Update camera mode locations
	 */
	public void updateCameraModeLocations() {
		if (cameraMode) {
			for (Player pl : UserInfo.getOnlinePlayers(users.keySet())) {
				// flying
				if (!pl.isFlying()) pl.setFlying(true);
				// validate location
				Location loc = QuestCreator.inst().getQuestManager().getCameraModeLocations().get(pl.getUniqueId());
				double distance = loc == null ? 6D : Utils.distance(pl.getLocation(), loc);
				// if distance is more than 5 blocks they most likely were teleported (or weren't registered yet), so update location
				if (distance > 5D) {
					QuestCreator.inst().getQuestManager().getCameraModeLocations().put(pl.getUniqueId(), pl.getLocation());
				}
				// otherwise teleport them to the latest camera mode location
				else if (QuestCreator.inst().getCameraModeLockView() ? true : distance > 0.2D) {
					pl.teleport(loc, TeleportCause.PLUGIN);
				}
			}
		}
	}

	/**
	 * Mark an item as limited (can't be dropped, moved, etc)
	 * @param item the item to be limited
	 * @return the modified NBT item
	 */
	public ItemStack linkItem(ItemStack item) {
		try {
			// save dura and data
			short dura = item.getDurability();
			byte data = ServerVersion.IS_1_13 ? (byte) -1 : item.getData().getData();
			// set nbt
			NBTItem nbt = new NBTItem(item);
			if (!nbt.hasKey(QCUtils.NBT_TAG_QUEST)) {
				nbt.setString(QCUtils.NBT_TAG_QUEST, uuid.toString());
				item = nbt.getItem();
			}
			// reapply dura and data because it bugs in legacy versions
			item.setDurability(dura);
			if (data > (byte) -1) {
				item.setData(new MaterialData(item.getType(), data));
			}
		} catch (Throwable ignored) {
			ignored.printStackTrace();
			items.add(Utils.serializeItemKey(item, false));
			mustSave();
		}
		return item;
	}

	/**
	 * @return true if this item is marked as limited
	 */
	public boolean isItemLinked(ItemStack item) {
		try {
			NBTItem nbt = new NBTItem(item);
			if (nbt.hasKey(QCUtils.NBT_TAG_QUEST)) {
				return nbt.getString(QCUtils.NBT_TAG_QUEST).equals(uuid.toString());
			}
		} catch (Throwable ignored) {
			ignored.printStackTrace();
		}
		return items.contains(Utils.serializeItemKey(item, false));
	}

	/**
	 * Mark an entity as protected (can't be killed by players that aren't in the quest)
	 * @param entity the entity to be protected
	 */
	public void linkMob(Entity entity) {
		try {
			NBTEntity nbt = new NBTEntity(entity);
			if (!nbt.hasKey(QCUtils.NBT_TAG_QUEST)) {
				nbt.setString(QCUtils.NBT_TAG_QUEST, uuid.toString());
			}
		} catch (Throwable ignored) {
			ignored.printStackTrace();
			mobs.add(entity.getUniqueId());
			mustSave();
		}
	}

	/**
	 * @return true if this entity is marked as limited
	 */
	public boolean isMobLinked(Entity entity) {
		try {
			NBTEntity nbt = new NBTEntity(entity);
			if (nbt.hasKey(QCUtils.NBT_TAG_QUEST)) {
				return nbt.getString(QCUtils.NBT_TAG_QUEST).equals(uuid.toString());
			}
		} catch (Throwable ignored) {
			ignored.printStackTrace();
		}
		return mobs.contains(entity.getUniqueId());
	}

	public boolean mustHideChat(UserInfo user) {
		for (ActiveBranch branch : currentBranches.values()) {
			if (branch.getActiveObject().isHideChat()) {
				return true;
			}
		}
		Map<String, ActiveBranch> individualBranches = currentIndividualBranches.get(user);
		if (individualBranches != null) {
			for (ActiveBranch branch : individualBranches.values()) {
				if (branch.getActiveObject().isHideChat()) {
					return true;
				}
			}
		}
		return false;
	}

	// ------------------------------------------------------------
	// Start the quest
	// ------------------------------------------------------------

	/**
	 * Start the quest
	 * 
	 */
	public void start(StartCause startCause) {
		if (started <= 0L) {
			this.startCause = startCause;
			this.started = System.currentTimeMillis();
			this.lastUpdate = System.currentTimeMillis();
			// register
			this.mustSave();
			QuestCreator.inst().getData().getQuests().add(this);
			// initialize branches
			Player leader = getLeader().toPlayer();
			for (Branch branch : getModel().getBranches().getElements().values()) {
				if (branch.getStartsDirectly(leader)) {
					ActiveBranch activeBranch = new ActiveBranch(this, branch);
					activeBranch.initializeActiveObject(branch.getStartsAt(leader));
					currentBranches.put(branch.getId(), activeBranch);
					QuestCreator.inst().pluginLog(this, null, activeBranch.getBranchId(), null, null, "AUTO STARTED BRANCH");
				}
			}
			// scoreboard
			for (Player player : UserInfo.getOnlinePlayers(getUsers())) {
				QuestCreator.inst().getQuestManager().updateScoreboard(player);
			}
		}
	}

	// ------------------------------------------------------------
	// Progress
	// ------------------------------------------------------------

	/**
	 * Attempt to progress the quest
	 * @param event the event to check, or null if none
	 * @param player the player associated to the event, or null if no event or it's not a player event
	 * @param playerChecks true if the checks related to the player must be done, or false if it musn't be done or if there's no player parameter
	 * @param doneCallback the callback that'll be called when the check is completed ; it can be executed right after, or after a resync if this method wasn't called from the server primary thread
	 * @return true if any direct progress was made with the event checked
	 */
	public boolean progressAttempt(Event event, final Player player, boolean playerChecks, boolean progressTimerIfNoEventProgress, final boolean timerCall, final ProgressCallback doneCallback) {
		// quest is not active
		if (!getState().isActive() || stopping) {
			doneCallback.callback(ProgressResult.NO_PROGRESS);
			return false;
		}

		// quest is active but shouldn't be
		Player leader = getLeader().toPlayer();
		if (leader == null || !getLeader().isCurrentProfile()) {
			pauseQuest();
			doneCallback.callback(ProgressResult.PAUSED_QUEST);
			return false;
		}

		// took too much time
		int maxMinutes = getModel().getTimeLimit(leader);
		if (maxMinutes > 0 && System.currentTimeMillis() - started > (long) (maxMinutes * 60 * 1000)) {
			stop(StopCause.TIME_LIMIT, false, true, false);
			doneCallback.callback(ProgressResult.STOPPED_QUEST);
			return true;
		}

		// check branches in this thread if there's an event (to eventually cancel the event)
		int progressedEvent = 0;
		if (event != null) {
			for (ActiveBranch activeBranch : currentBranches.values()) {
				BranchProgressAttemptResult result = activeBranch.progressAttempt(event, player, playerChecks, timerCall);
				if (result.isAtLeast(BranchProgressAttemptResult.PROGRESS)) {
					++progressedEvent;
				}
			}
		}

		// check individual branches in this thread if there's an event (to eventually cancel the event)
		if (event != null) {
			for (UserInfo individual : currentIndividualBranches.keySet()) {
				for (ActiveBranch activeBranch : currentIndividualBranches.get(individual).values()) {
					BranchProgressAttemptResult result = activeBranch.progressAttempt(event, player, playerChecks, timerCall);
					if (result.isAtLeast(BranchProgressAttemptResult.PROGRESS)) {
						++progressedEvent;
					}
				}
			}
		}

		// progress timer after that
		if (event == null || progressedEvent == 0 ? progressTimerIfNoEventProgress : true) {
			// eventually resync to keep going (for timer calls or other things that needs to be sync)
			final Wrapper<Integer> progressed = new Wrapper<Integer>(progressedEvent);
			if (Bukkit.isPrimaryThread()) {
				progressAttemptSync(progressed, player, timerCall, doneCallback);
			} else {
				new BukkitRunnable() {
					@Override
					public void run() {
						progressAttemptSync(progressed, player, timerCall, doneCallback);
					}
				}.runTask(QuestCreator.inst());
			}
		}

		// return true if any progress was made due to the event
		return progressedEvent > 0;
	}

	private void progressAttemptSync(Wrapper<Integer> progressed, Player lastEventPlayer, boolean timerCall, ProgressCallback doneCallback) {
		// check branches
		for (ActiveBranch activeBranch : Utils.asList(currentBranches.values())) {
			// progress
			BranchProgressResult result = progressAttemptBranchSync(progressed, activeBranch, lastEventPlayer, timerCall);
			if (result.ordinal() >= BranchProgressResult.BRANCH_PROGRESSED.ordinal()) {
				progressed.setValue(progressed.getValue() + 1);
			}
			// that branch ended the quest
			if (result.equals(BranchProgressResult.STOPPED_QUEST)) {
				doneCallback.callback(ProgressResult.STOPPED_QUEST);
				return;
			}
		}

		// check individual branches
		for (UserInfo individual : Utils.asList(currentIndividualBranches.keySet())) {
			for (ActiveBranch activeBranch : Utils.asList(currentIndividualBranches.get(individual).values())) {
				// progress
				BranchProgressResult result = progressAttemptBranchSync(progressed, activeBranch, lastEventPlayer, timerCall);
				if (result.ordinal() >= BranchProgressResult.BRANCH_PROGRESSED.ordinal()) {
					progressed.setValue(progressed.getValue() + 1);
				}
				// that branch ended the quest
				if (result.equals(BranchProgressResult.STOPPED_QUEST)) {
					doneCallback.callback(ProgressResult.STOPPED_QUEST);
					return;
				}
			}
		}

		// clean current branches if ended or no active object
		for (String branchId : Utils.asList(currentBranches.keySet())) {
			ActiveBranch activeBranch = currentBranches.get(branchId);
			if (activeBranch.getActiveObject().getObjectsIds().isEmpty()) {
				currentBranches.remove(branchId);
				QuestCreator.inst().error("Branch " + branchId + " of quest " + modelId + " has no active objects, ending it");
			}
		}

		// clean current individual branches if ended or no active object
		for (UserInfo user : Utils.asList(currentIndividualBranches.keySet())) {
			Map<String, ActiveBranch> userMap = currentIndividualBranches.get(user);
			for (String branchId : Utils.asList(userMap.keySet())) {
				ActiveBranch activeBranch = userMap.get(branchId);
				if (activeBranch.getActiveObject().getObjectsIds().isEmpty()) {
					userMap.remove(branchId);
					QuestCreator.inst().error("Branch " + branchId + " of quest " + modelId + " for individual " + user.toStringName() + " has no active objects, ending it");
				}
			}
			if (userMap.isEmpty()) {
				currentIndividualBranches.remove(user);
			}
		}

		// end if no running branches
		if (currentBranches.isEmpty() && currentIndividualBranches.isEmpty()) {
			stop(StopCause.INVALID_NO_BRANCHES, false, false, true);
			QuestCreator.inst().error("Quest with model " + modelId + " has no active branches or active individual branches, ending quest (INVALID)");
			doneCallback.callback(ProgressResult.STOPPED_QUEST);
			return;
		}

		// update GPS on timer calls
		if (lastEventPlayer == null) {
			ensureHasGPS();
		}

		// progressed
		if (progressed.getValue() > 0) {
			this.mustSave();
			doneCallback.callback(ProgressResult.PROGRESSED_QUEST);
		}
		// no progress
		else {
			doneCallback.callback(ProgressResult.NO_PROGRESS);
		}
	}

	public static interface ProgressCallback {
		public void callback(ProgressResult result);
	}

	public static enum ProgressResult {
		NO_PROGRESS,
		PROGRESSED_QUEST,
		PAUSED_QUEST,
		STOPPED_QUEST
	}

	private BranchProgressResult progressAttemptBranchSync(Wrapper<Integer> progressed, ActiveBranch activeBranch, Player lastEventPlayer, boolean timerCall) {
		// no progress
		BranchProgressAttemptResult branchResult = activeBranch.progressAttempt(null, null, false, timerCall);
		if (branchResult.equals(BranchProgressAttemptResult.NONE)) {
			return BranchProgressResult.NO_PROGRESS;
		}
		// log
		UserInfo individual = activeBranch.getIndividual();
		String forIndividual = individual == null ? "" : " (for individual " + individual.toStringName() + ")";
		QuestCreator.inst().pluginLog(this, forIndividual, activeBranch.getBranchId() + "-" + activeBranch.getActiveObject().getObjectsIds() + "}", null, null, "Checked branch, result is " + branchResult.toString());
		// not completed
		if (!branchResult.equals(BranchProgressAttemptResult.COMPLETE)) {
			return BranchProgressResult.NO_PROGRESS;
		}
		// post message and sound
		QObject object = getValidBranchObject(activeBranch.getBranchId(), activeBranch.getActiveObject().getObjectId());
		object.postMessageSound(this);
		// apply goto
		Player leader = getLeader().toPlayer();
		Goto objectGoto = activeBranch.getActiveObject().getCustomGoto() != null ? activeBranch.getActiveObject().getCustomGoto() : object.getGoto(leader);
		ApplyGotoResult gotoResult = objectGoto == null || objectGoto.getType() == null || objectGoto.getType().equals(Goto.Type.NONE) ? ApplyGotoResult.NONE : applyGoto(activeBranch, objectGoto);
		// quest end
		if (gotoResult.equals(ApplyGotoResult.END)) {
			progressed.setValue(progressed.getValue() + 1);
			return BranchProgressResult.STOPPED_QUEST;
		}
		// branch end
		else if (gotoResult.equals(ApplyGotoResult.BRANCH) || gotoResult.equals(ApplyGotoResult.NONE)) {
			progressed.setValue(progressed.getValue() + 1);
			if (individual != null) {
				Map<String, ActiveBranch> userMap = currentIndividualBranches.get(individual);
				if (userMap != null) {
					userMap.remove(activeBranch.getBranchId());
					if (userMap.isEmpty()) {
						currentIndividualBranches.remove(individual);
					}
				}
			} else {
				currentBranches.remove(activeBranch.getBranchId());
			}
		}
		// object : keep going
		else if (gotoResult.equals(ApplyGotoResult.OBJECT)) {
			progressed.setValue(progressed.getValue() + 1);
			return progressAttemptBranchSync(progressed, activeBranch, lastEventPlayer, timerCall);
		}
		// goto start branches
		List<String> gotoStartBranches = object.getGotoStartBranches(leader);
		if (gotoStartBranches != null) {
			for (String branchId : gotoStartBranches) {
				// invidivual
				if (individual != null) {
					QuestCreator.inst().pluginLog(this, forIndividual, branchId, null, null, "STARTING BRANCH");
					Branch newBranch = getValidBranch(branchId);
					ActiveBranch newBranchProgress = new ActiveBranch(this, newBranch, individual);
					newBranchProgress.initializeActiveObject(newBranch.getStartsAt(leader));
					setCurrentIndividualBranch(individual, newBranchProgress);
				}
				// general
				else {
					QuestCreator.inst().pluginLog(this, null, branchId, null, null, "STARTING BRANCH");
					Branch newBranch = getValidBranch(branchId);
					ActiveBranch newBranchProgress = new ActiveBranch(this, newBranch);
					newBranchProgress.initializeActiveObject(newBranch.getStartsAt(leader));
					setCurrentBranch(newBranchProgress);
				}
			}
		}
		// goto start individual branches
		List<String> gotoStartIndividualBranches = object.getGotoStartIndividualBranches(leader);
		if (gotoStartIndividualBranches != null) {
			for (String branchId : gotoStartIndividualBranches) {
				// no last progressed player
				if (lastEventPlayer == null) {
					QuestCreator.inst().error("Couldn't start branch " + branchId + " in quest " + getModelId() + " (leader " + getLeader().toOfflinePlayer().getName() + ") : this goto wasn't directly called after a player object (there must be 'wait' options or something that pauses the progression)");
				}
				// is already in an individual branch
				else if (individual != null) {
					QuestCreator.inst().error("Couldn't start branch " + branchId + forIndividual + " in quest " + getModelId() + " (leader " + getLeader().toOfflinePlayer().getName() + ") : we're already in an individual branch");
				}
				// we're in a general branch, we can start
				else {
					individual = new UserInfo(lastEventPlayer);
					forIndividual = " (for individual " + individual.toStringName() + ")";
					Branch newBranch = getValidBranch(branchId);
					ActiveBranch newBranchProgress = new ActiveBranch(this, newBranch, individual);
					newBranchProgress.initializeActiveObject(newBranch.getStartsAt(getLeader().toPlayer()));
					setCurrentIndividualBranch(individual, newBranchProgress);
					QuestCreator.inst().pluginLog(this, forIndividual, branchId, null, null, "STARTED BRANCH");
				}
			}
		}
		// branch wasn't ended
		if (individual != null) {
			Map<String, ActiveBranch> userMap = currentIndividualBranches.get(individual);
			if (userMap != null && userMap.containsKey(activeBranch.getBranchId())) {
				return BranchProgressResult.NO_PROGRESS;
			}
		} else if (currentBranches.containsKey(activeBranch.getBranchId())) {
			return BranchProgressResult.NO_PROGRESS;
		}
		// branch was ended
		return BranchProgressResult.BRANCH_STOPPED;
	}

	private static enum BranchProgressResult {
		NO_PROGRESS,
		BRANCH_PROGRESSED,
		BRANCH_STOPPED,
		STOPPED_QUEST
	}

	private ApplyGotoResult applyGoto(ActiveBranch activeBranch, Goto gotoToApply) {
		if (gotoToApply != null) {
			// goes to object
			Player leader = getLeader().toPlayer();
			String forIndividual = activeBranch.getIndividual() != null ? " for individual " + activeBranch.getIndividual().toStringName() : "";
			if (gotoToApply.getType().equals(Goto.Type.OBJECT)) {
				// check for chance
				QObject nextObj = getValidBranchObject(activeBranch.getBranchId(), gotoToApply.getSetting());
				// if unlucky, we skip and apply goto of this object
				Integer chance = nextObj.getChance(leader);
				if (chance != null && chance >= 0 && chance <= 100 && Utils.random(0, 100) > chance) {
					QuestCreator.inst().pluginLog(this, forIndividual, activeBranch.getBranchId(), nextObj.getId(), null, "GOTO OBJECT (no chance in previous one)");
					return applyGoto(activeBranch, nextObj.getGoto(leader));
				}
				// initialize next object and continue
				QuestCreator.inst().pluginLog(this, forIndividual, activeBranch.getBranchId(), nextObj.getId(), null, "GOTO OBJECT");
				activeBranch.initializeActiveObject(nextObj.getId());
				return ApplyGotoResult.OBJECT;
			}
			// goes to branch
			if (gotoToApply.getType().equals(Goto.Type.BRANCH)) {
				// invidivual
				UserInfo individual = activeBranch.getIndividual();
				String branchId = gotoToApply.getSetting();
				if (individual != null) {
					QuestCreator.inst().pluginLog(this, forIndividual, branchId, null, null, "STARTING BRANCH");
					Branch newBranch = getValidBranch(branchId);
					ActiveBranch newBranchProgress = new ActiveBranch(this, newBranch, individual);
					newBranchProgress.initializeActiveObject(newBranch.getStartsAt(leader));
					setCurrentIndividualBranch(individual, newBranchProgress);
					// remove current branch
					Map<String, ActiveBranch> map = currentIndividualBranches.get(individual);
					if (map != null) {
						map.remove(activeBranch.getBranchId());
					}
				}
				// general
				else {
					QuestCreator.inst().pluginLog(this, null, branchId, null, null, "STARTING BRANCH");
					Branch newBranch = getValidBranch(branchId);
					ActiveBranch newBranchProgress = new ActiveBranch(this, newBranch);
					newBranchProgress.initializeActiveObject(newBranch.getStartsAt(leader));
					setCurrentBranch(newBranchProgress);
					// remove current branch
					currentBranches.remove(activeBranch.getBranchId());
				}
				return ApplyGotoResult.BRANCH;
			}
			// goes to quest end, stop and return
			else if (gotoToApply.getType().equals(Goto.Type.QUEST_SUCCESS)) {
				stop(StopCause.END_SUCCESS, true, true, false);
				return ApplyGotoResult.END;
			} else if (gotoToApply.getType().equals(Goto.Type.QUEST_FAIL)) {
				stop(StopCause.END_FAIL, false, true, false);
				return ApplyGotoResult.END;
			} else if (gotoToApply.getType().equals(Goto.Type.QUEST_CANCEL)) {
				stop(StopCause.GOTO_CANCEL, false, false, true);
				return ApplyGotoResult.END;
			}
		}
		// none
		return ApplyGotoResult.NONE;
	}

	private static enum ApplyGotoResult {
		END,
		OBJECT,
		BRANCH,
		NONE;
	}

	// ------------------------------------------------------------
	// Branches
	// ------------------------------------------------------------

	/**
	 * @param branchId the branch id
	 * @return the branch with the specified id
	 * @throws QuestError if none found
	 */
	public Branch getValidBranch(String branchId) {
		Branch branch = getModel().getBranch(branchId);
		if (branch == null && !stopping) {
			stop(StopCause.INVALID_BRANCH, false, false, false);
			throw new QuestError("Could not find branch with id " + branchId + " for quest with model " + modelId + ", stopped quest");
		}
		return branch;
	}

	/**
	 * @param branchId the branch id
	 * @param objectId the object id
	 * @return the object with the specified id (in the specified branch)
	 * @throws QuestError if none found
	 */
	public QObject getValidBranchObject(String branchId, String objectId) {
		Branch branch = getValidBranch(branchId);
		QObject object = branch.getObject(objectId);
		if (object == null && !stopping) {
			stop(StopCause.INVALID_OBJECT, false, false, false);
			throw new QuestError("Could not find object with id " + objectId + " for branch " + branchId + " for quest with model " + modelId + ", stopped quest");
		}
		return object;
	}

	/**
	 * @param branchId the branch id
	 * @return an active branch
	 */
	public ActiveBranch getCurrentBranch(String branchId) {
		return currentBranches.get(branchId);
	}

	public Map<String, ActiveBranch> getCurrentBranches() {
		return currentBranches;
	}

	/** @return a list containing the ids of the current branches */
	public List<String> getCurrentBranchesIds() {
		return Utils.asList(currentBranches.keySet());
	}

	public void setCurrentBranch(ActiveBranch branch) {
		currentBranches.put(branch.getBranchId(), branch);
		mustSave();
	}

	/**
	 * @param branchId the branch id
	 * @return an active branch
	 */
	public ActiveBranch getCurrentIndividualBranch(UserInfo individual, String branchId) {
		return getCurrentIndividualBranches(individual).get(branchId);
	}

	/** @return a list containing the ids of the current branches */
	public List<String> getCurrentIndividualBranchesIds(UserInfo individual) {
		return Utils.asList(getCurrentIndividualBranches(individual).keySet());
	}

	public Map<UserInfo, Map<String, ActiveBranch>> getCurrentIndividualBranches() {
		return currentIndividualBranches;
	}

	private Map<String, ActiveBranch> getCurrentIndividualBranches(UserInfo individual) {
		Map<String, ActiveBranch> map = currentIndividualBranches.get(individual);
		if (map == null) currentIndividualBranches.put(individual, map = new HashMap<String, ActiveBranch>());
		return map;
	}

	public void setCurrentIndividualBranch(UserInfo individual, ActiveBranch branch) {
		getCurrentIndividualBranches(individual).put(branch.getBranchId(), branch);
		mustSave();
	}

	// ----------------------------------------------------------------------
	// Pause quest
	// ----------------------------------------------------------------------

	public static enum PauseResult {

		ALREADY_PAUSED,
		MUST_SAVE,
		MUST_DELETE;

	}

	/**
	 * Pause the quest
	 * @param save if must save the data now
	 * @return true if the quest was paused
	 */
	public PauseResult pauseQuest() {
		// is paused
		if (isPaused()) {
			return PauseResult.ALREADY_PAUSED;
		}

		// state
		this.state = QuestState.PAUSED;
		this.lastUpdate = System.currentTimeMillis();
		mustSave();

		// camera mode settings
		if (isCameraMode()) {
			for (Player pl : UserInfo.getOnlinePlayers(users.keySet())) {
				// update fly settings
				pl.setAllowFlight(pl.getGameMode().equals(GameMode.CREATIVE) ? true : cameraMode);
				pl.setFlying(cameraMode);
				// show and speed
				Utils.showToAll(pl);
				Utils.resetFlySpeed(pl);
				Utils.resetWalkSpeed(pl);
			}
		}

		// stop GPS
		stopGPS();

		// log
		QuestCreator.inst().pluginLog(this, null, null, null, null, "PAUSED QUEST ");

		// save
		QuestSaving saving = getModel().getSaving(getLeader().toPlayer());
		return saving == null || saving.equals(QuestSaving.PLAYER_EPHEMERIAL) ? PauseResult.MUST_DELETE : PauseResult.MUST_SAVE;
	}

	/**
	 * Resume the quest
	 * @return true if the quest was resumed and must be saved
	 */
	public boolean resumeQuest() {
		// can't resume because leader isn't online
		Player leader = getLeader().toPlayer();
		if (leader == null || !getLeader().isCurrentProfile()) {
			return false;
		}

		// add pause time
		pauseTime += System.currentTimeMillis() - lastUpdate;

		// state
		state = QuestState.RUNNING;
		lastUpdate = System.currentTimeMillis();
		mustSave();

		// camera mode settings
		if (isCameraMode()) {
			for (Player pl : UserInfo.getOnlinePlayers(users.keySet())) {
				// update fly settings
				pl.setAllowFlight(pl.getGameMode().equals(GameMode.CREATIVE) ? true : cameraMode);
				pl.setFlying(cameraMode);
				// show and fly speed
				Utils.hideFromAll(pl);
				pl.setFlySpeed(0.005F);

			}
		}

		// reinitialize current branches
		List<ActiveBranch> checkpointBranches = new ArrayList<ActiveBranch>();
		for (final ActiveBranch activeBranch : currentBranches.values()) {
			// has checkpoint ?
			if (activeBranch.getLatestCheckpointId() != null) {
				checkpointBranches.add(activeBranch);
			}
			// no checkpoint
			else {
				// send choices pre message/sound and choices
				for (String objectId : activeBranch.getActiveObject().getObjectsIds()) {
					final QObject object = getValidBranchObject(activeBranch.getBranchId(), objectId);
					if (object instanceof ObjectDiverge) {
						new BukkitRunnable() {
							@Override
							public void run() {
								object.preMessageSound(Quest.this);
								((ObjectDiverge) object).sendChoices(Quest.this, activeBranch);
							}
						}.runTaskLater(QuestCreator.inst(), 20L);
					}
				}
			}
		}

		// apply checkpoints
		for (ActiveBranch activeBranch : checkpointBranches) {
			QObject obj = getValidBranchObject(activeBranch.getBranchId(), activeBranch.getLatestCheckpointId());
			if (!obj.getType().equals(QObjectType.SERVER_CHECKPOINT_CREATE)) {
				QuestCreator.inst().error("Couldn't resume quest to checkpoint " + activeBranch.getLatestCheckpointId() + " (not a checkpoint object) for branch " + activeBranch.getBranchId() + " in quest " + getModel().getId() + " (leader " + getLeader().toStringName() + ")");
			} else {
				// apply goto
				Goto restartGoto = ((ObjectServerCheckpointCreate) obj).getRestartGoto(leader);
				ApplyGotoResult gotoResult = restartGoto == null || restartGoto.getType() == null || restartGoto.getType().equals(Goto.Type.NONE) ?
						ApplyGotoResult.NONE : applyGoto(activeBranch, restartGoto);
				// result
				if (gotoResult.equals(ApplyGotoResult.END)) {
					return true;
				} else if (gotoResult.equals(ApplyGotoResult.BRANCH) || gotoResult.equals(ApplyGotoResult.NONE)) {
					if (activeBranch.getIndividual() != null) {
						Map<String, ActiveBranch> userMap = currentIndividualBranches.get(activeBranch.getIndividual());
						if (userMap != null) {
							userMap.remove(activeBranch.getBranchId());
							if (userMap.isEmpty()) {
								currentIndividualBranches.remove(activeBranch.getIndividual());
							}
						}
					} else {
						currentBranches.remove(activeBranch.getBranchId());
					}
				}
			}
		}

		// log
		QuestCreator.inst().pluginLog(this, null, null, null, null, "RESUMED QUEST ");
		return true;
	}

	/**
	 * @return true if the quest is paused
	 */
	public boolean isPaused() {
		return state.equals(QuestState.PAUSED);
	}

	// ----------------------------------------------------------------------
	// Stop quest
	// ----------------------------------------------------------------------

	/**
	 * Stop the quest
	 * @param stopCause the cause
	 * @param succeed true if the player succeed the quest
	 * @param executePostObjects true if post objects (success/fail) should be executed
	 * @param executeCancelObjects true if the cancel objects should be executed
	 */
	private transient boolean stopping = false;

	public void stop(StopCause stopCause, boolean succeed, boolean executePostObjects, boolean executeCancelObjects) {
		if (stopping) {
			return;
		}

		// assign stopped state
		stopping = true;
		this.state = QuestState.ENDED;
		this.ended = System.currentTimeMillis();
		this.stopCause = stopCause;

		// remove quest and file
		QuestCreator.inst().getData().getQuests().delete(this.getUniqueId());

		// reset camera mode
		if (isCameraMode()) {
			for (Player pl : UserInfo.getOnlinePlayers(users.keySet())) {
				// update fly settings
				pl.setAllowFlight(pl.getGameMode().equals(GameMode.CREATIVE) ? true : false);
				pl.setFlying(false);
				// show and speed
				Utils.showToAll(pl);
				Utils.resetFlySpeed(pl);
				Utils.resetWalkSpeed(pl);
			}
		}

		// more things if model isn't null
		Player leader = getLeader().toPlayer();
		if (model != null) {
			// post objects
			if (executePostObjects) {
				try {
					if (succeed) {
						for (QObject object : model.getSuccessObjects().getElements().values()) {
							runPostObject(object, "Couldn't execute success object " + object.getId() + " for quest " + model.getId());
						}
					} else {
						for (QObject object : model.getFailObjects().getElements().values()) {
							runPostObject(object, "Couldn't execute fail object " + object.getId() + " for quest " + model.getId());
						}
					}
				} catch (Throwable exception) {
					exception.printStackTrace();
					QuestCreator.inst().error("Couldn't execute " + (succeed ? "success" : "fail") + " objects for quest " + model.getId());
				}
			}

			// cancel objects
			if (executeCancelObjects && model != null) {
				try {
					for (QObject object : model.getCancelObjects().getElements().values()) {
						runPostObject(object, "Couldn't execute cancel object " + object.getId() + " for quest " + model.getId());
					}
				} catch (Throwable exception) {
					exception.printStackTrace();
					QuestCreator.inst().error("Couldn't execute cancel objects for quest " + model.getId());
				}
			}

			// stop gps
			stopGPS();

			// parse cooldown
			Cooldown cooldown = model.getCooldown(leader);
			QuestUserRole cooldownRole = model.getCooldownOnlyForRole(leader);
			long cooldownMillis = -1L;
			if (cooldown != null) {
				if (cooldown.getType().equals(Cooldown.Type.ENABLED) || (cooldown.getType().equals(Cooldown.Type.ENABLED_SUCCESS) && succeed) || (cooldown.getType().equals(Cooldown.Type.ENABLED_FAIL) && !succeed)) {
					try {
						cooldownMillis = Utils.getMinutesInMillis(Integer.parseInt(PlaceholderParser.parseAll(leader, cooldown.getSetting())));
					} catch (Throwable exception) {
						exception.printStackTrace();
						QuestCreator.inst().error("Can't parse cooldown " + cooldown.getSetting() + " for quest " + getModelId() + " (leader " + leader.getName() + ")");
					}
				}
			}

			// players
			QuestUserRole completeRole = model.getCompleteOnlyForRole(leader);
			for (UserInfo user : users.keySet()) {
				// qc user
				QCUser qcUser = QCUser.get(user);
				if (qcUser != null) {
					// cooldown
					boolean save = false;
					if (cooldownMillis > -1L && (cooldownRole == null ? true : hasRole(user, cooldownRole))) {
						qcUser.setCooldownEnd(modelId, System.currentTimeMillis() + cooldownMillis, false);
						save = true;
					}
					// succeed, so set completed
					if (succeed && (completeRole == null ? true : hasRole(user, completeRole))) {
						qcUser.addQuestHistory(new QuestHistoryElement(uuid, modelId, followedPath, started, lastUpdate, ended, pauseTime, startCause, stopCause), false);
						save = true;
					}
					// save
					if (save) {
						qcUser.pushAsync();
					}
				}

				// player
				Player player = user.toPlayer();
				if (player != null) {
					// success message
					if (model.getSendStatusMessage(leader)) {
						if (succeed) {
							QCLocale.MSG_QUESTCREATOR_QUESTENDSUCCESS.send(player, "{quest}", model.getName(player));
						} else {
							if (stopCause.equals(StopCause.TIME_LIMIT)) {
								QCLocale.MSG_QUESTCREATOR_QUESTENDMAXTIME.send(player, "{quest}", model.getName(player), "{time}", Utils.formatDurationSeconds(model.getTimeLimit(player) * 60));
							} else {
								QCLocale.MSG_QUESTCREATOR_QUESTEND.send(player, "{quest}", model.getName(player));
							}
						}
					}
					// stats
					String stat = succeed ?
							"questcreator_" + (users.size() > 1 ? "coop_" : "") + "quests_ended"
							: (stopCause.equals(StopCause.END_FAIL) ? "questcreator_" + (users.size() > 1 ? "coop_" : "") + "quests_failed" : null);
					if (stat != null) {
						StatisticsBoard stats = GCore.inst().getData().getStatistics();
						stats.set(stat, player.getUniqueId(), stats.get(stat, player.getUniqueId()) + 1);
					}
					// auto start quests
					QuestCreator.inst().getQuestManager().autoStartQuests(player);
					// scoreboard
					QuestCreator.inst().getQuestManager().updateScoreboard(player);
				}
			}
		}

		// log
		QuestCreator.inst().pluginLog(this, null, null, null, null, "STOPPED QUEST");

		// event
		Bukkit.getPluginManager().callEvent(new QuestStopEvent(this, succeed));

		// update queues and auto start quests
		QuestCreator.inst().getData().getQuestQueue().startQuestQueues();
	}

	private void runPostObject(QObject object, String errorLog) {
		try {
			if (object.getType().getCategory().equals(Category.SERVER)) {
				object.progressAttempt(this, new ActiveBranch(uuid, null), new ObjectProgression(this), null, null, false);
			}
		} catch (Throwable exception) {
			exception.printStackTrace();
			QuestCreator.inst().error(errorLog);
		}
	}

	// ----------------------------------------------------------------------
	// Players
	// ----------------------------------------------------------------------

	/**
	 * Get users
	 * @param roles if you want to select only specific roles
	 */
	public Set<UserInfo> getUsers(QuestUserRole... roles) {
		return getUsers(roles == null || roles.length == 0 || roles[0] == null ? null : Utils.asList(roles));
	}

	/**
	 * Get users
	 * @param roles if you want to select only specific roles
	 */
	public Set<UserInfo> getUsers(Collection<QuestUserRole> roles) {
		if (roles == null || roles.isEmpty() || roles.iterator().next() == null) {
			return Collections.unmodifiableSet(users.keySet());
		} else {
			Set<UserInfo> result = new HashSet<UserInfo>();
			for (UserInfo user : users.keySet()) {
				if (roles.contains(users.get(user))) {
					result.add(user);
				}
			}
			return Collections.unmodifiableSet(result);
		}
	}

	/**
	 * Get leader
	 */
	public UserInfo getLeader() {
		Set<UserInfo> result = getUsers(QuestUserRole.LEADER);
		return result.isEmpty() ? null : result.iterator().next();
	}

	/**
	 * Get coop users
	 */
	public Set<UserInfo> getCoopUsers() {
		return getUsers(QuestUserRole.PLAYER);
	}

	/**
	 * @return true if the specified user is in this quest
	 */
	public boolean isUser(UserInfo user) {
		return users.containsKey(user);
	}

	/**
	 * @return true if one of the specified users is in this quest
	 */
	public boolean isAtLeastOneUser(Collection<UserInfo> usrs) {
		for (UserInfo user : users.keySet()) {
			if (usrs.contains(user)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @return true if the user has the specified role
	 */
	public boolean hasRole(UserInfo user, QuestUserRole role) {
		QuestUserRole r = users.get(user);
		return r != null && r.equals(role);
	}

	/**
	 * Remove a coop user
	 * @param user the coop user to remove
	 */
	public void removeCoopUser(UserInfo user) {
		if (hasRole(user, QuestUserRole.PLAYER)) {
			QCLocale.MSG_QUESTCREATOR_COOPQUIT.send(UserInfo.getOnlinePlayers(getUsers()), "{quest}", getModel().getName(getLeader().toPlayer()), "{player}", user.toOfflinePlayer().getName());
			users.remove(user);
		}
	}

	// ----------------------------------------------------------------------
	// Text
	// ----------------------------------------------------------------------

	/**
	 * @param includeVariables include the variables and their values
	 * @param includeProgression include the branches progress
	 * @return an array containing the replacers and their values : <code>{"{replacer}", [value], ...}</code>
	 */
	public Object[] getMessageReplacers(boolean includeVariables, boolean includeProgression) {
		if (isPaused()) {
			return new Object[0];
		}

		// vars
		List<Object> replacers = new ArrayList<Object>();
		Player leader = getLeader().toPlayer();

		// variables
		if (includeVariables && leader != null) {
			QCUser user = QCUser.get(leader);
			for (String variable : user.getVariables()) {
				replacers.add("{variable:" + variable + "}");
				replacers.add(user.getVariable(variable));
			}
		}

		// progression
		if (includeProgression && leader != null) {
			String currentObjectiveName = null;
			String currentObjectiveProgress = null;
			String currentObjectiveGoal = null;
			// get progression
			Pair<ActiveBranch, QObject> active = getActivePlayerObject();
			if (active != null && active.getA().getActiveObject().getWaitingTime() <= 0) {// has active object and not in waiting time
				currentObjectiveName = active.getB().getProgressName(leader);
				// named details
				if (currentObjectiveName != null) {
					ObjectProgression objectProgress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (objectProgress != null) {// has progression
						if (active.getB() instanceof DistanceObject) {// distance object
							DistanceObject distanceObject = (DistanceObject) active.getB();
							currentObjectiveProgress = Utils.round(distanceObject.getDistance(this, active.getA().getAllowedOnlinePlayers(this, active.getB(), leader)));
							currentObjectiveGoal = "-";
						} else {// regular object
							currentObjectiveProgress = Utils.round(objectProgress.getCurrent());
							currentObjectiveGoal = Utils.round(objectProgress.getGoal());
						}
					}
				}
			}
			// add replacers
			replacers.add("{objective}");
			replacers.add((currentObjectiveName != null ? currentObjectiveName : "/"));
			replacers.add("{objective_progress}");
			replacers.add(currentObjectiveProgress != null ? currentObjectiveProgress : "-");
			replacers.add("{objective_goal}");
			replacers.add(currentObjectiveGoal != null ? currentObjectiveGoal : "-");
		}

		// misc
		String modelName = leader != null ? getModel().getName(leader) : null;
		replacers.add("{quest}");
		replacers.add(modelName);
		replacers.add("{name}");
		replacers.add(modelName);
		replacers.add("{player}");
		replacers.add(getLeader().toOfflinePlayer().getName());

		// return
		return replacers.toArray();
	}

	/**
	 * @boolean admin enable admin vision (should all the objects and branches be visible)
	 * @return a list containing the detailed progression of the quest
	 */
	public List<String> getDetailedProgression(boolean scoreboard, boolean admin) {
		if (isPaused()) {
			return Utils.emptyList();
		}

		// vars
		List<String> detailedProgression = Utils.emptyList();

		// branches
		Player leader = getLeader().toPlayer();
		int count = -1;
		for (ActiveBranch activeBranch : currentBranches.values()) {
			// branch name
			if (++count > 0) detailedProgression.add("");
			Branch branch = getValidBranch(activeBranch.getBranchId());
			String branchNameSetting = branch.getName(leader);
			List<String> branchName = branchNameSetting == null && !admin ? QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAMESECRET.getLines() : QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAME.getLines("{branch_name}", (branchNameSetting == null ? "Branch '" + branch.getId() + "'" : branchNameSetting));
			if (!Utils.isContentEmpty(branchName)) detailedProgression.addAll(branchName);
			// objects progress
			for (String objectId : activeBranch.getActiveObject().getObjectsIds()) {
				QObject object = getValidBranchObject(branch.getId(), objectId);
				// object name and progress
				String progressNameSetting = object.getProgressName(leader);
				if (progressNameSetting == null && !admin) {
					detailedProgression.addAll(QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSECRET.getLines());
				} else {
					if (object instanceof DistanceObject) {
						DistanceObject distanceObject = (DistanceObject) object;
						Text msg = scoreboard ? QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCESCOREBOARD : QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCE;
						List<String> progressName = Utils.separateSentence(progressNameSetting == null ? object.getType().getId() : progressNameSetting, QuestCreator.inst().getConfiguration().getInt("progress_name_line_length_limit", 50), msg.getLine().substring(0, msg.getLine().indexOf('{')));
						detailedProgression.addAll(msg.getLines(
								"{objective_detail_name}", progressName,
								"{objective_detail_progress}", Utils.round(distanceObject.getDistance(this, activeBranch.getAllowedOnlinePlayers(this, object, leader)))));
					} else {
						ObjectProgression objectProgress = activeBranch.getActiveObject().getObjectProgression().get(objectId);
						Text msg = scoreboard ? QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSCOREBOARD : QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECT;
						List<String> progressName = Utils.separateSentence(progressNameSetting == null ? object.getType().getId() : progressNameSetting, QuestCreator.inst().getConfiguration().getInt("progress_name_line_length_limit", 50), msg.getLine().substring(0, msg.getLine().indexOf('{')));
						detailedProgression.addAll(msg.getLines(
								"{objective_detail_name}", progressName,
								"{objective_detail_progress}", Utils.round(Math.abs(objectProgress.getCurrent())),
								"{objective_detail_goal}", Utils.round(objectProgress.getGoal()),
								"{objective_detail_percentage}", (int) (objectProgress.calculatePercentage())));
					}
				}
			}
		}

		// return
		return detailedProgression;
	}

	/*** Send the actionbar to quest players  */
	public void sendActionbar() {
		sendActionbar(UserInfo.getOnlinePlayers(getUsers()));
	}

	/** Send the actionbar to players */
	public void sendActionbar(List<Player> players) {
		// object
		String actionbar = getActionbar();
		if (actionbar != null) {
			// get progression
			String detailedProgression = "/";
			Pair<ActiveBranch, QObject> active = getActivePlayerObject();
			if (active != null && active.getA().getActiveObject().getWaitingTime() <= 0) {// has active object and not in waiting time
				Player leader = getLeader().toPlayer();
				String progressNameSetting = active.getB().getProgressName(leader);
				// secret detail
				if (progressNameSetting == null) {
					detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBARSECRET.getLines().get(0);
				}
				// named
				else {
					ObjectProgression objectProgress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (objectProgress != null) {// has progression
						if (active.getB() instanceof DistanceObject) {// distance object
							DistanceObject distanceObject = (DistanceObject) active.getB();
							detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEACTIONBAR.getLines(
									"{objective_detail_name}", progressNameSetting,
									"{objective_detail_progress}", Utils.round(distanceObject.getDistance(this, active.getA().getAllowedOnlinePlayers(this, active.getB(), leader)))).get(0);
						} else {// regular object
							detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBAR.getLines(
									"{objective_detail_name}", progressNameSetting,
									"{objective_detail_progress}", Utils.round(Math.abs(objectProgress.getCurrent())),
									"{objective_detail_goal}", Utils.round(objectProgress.getGoal()),
									"{objective_detail_percentage}", (int) (objectProgress.calculatePercentage())).get(0);
						}
					}
				}
			}

			// bar
			String bar = new Replacer("{detailed_progression}", detailedProgression, getMessageReplacers(true, true)).apply(actionbar);
			for (Player pl : players) {
				QCUser user = QCUser.get(pl);
				if (user != null && user.isActionbarToggle()) {
					Compat.INSTANCE.sendActionBar(pl, bar);
				}
			}
		}
	}

	public String getActionbar() {
		Player leader = getLeader().toPlayer();
		String actionbar = getModel().getActionbar(leader);
		return actionbar != null && !Utils.unformat(Utils.format(actionbar.replace(" ", "").replace("\t", ""))).isEmpty() ? actionbar : null;
	}

	/*** Send the bossbar to quest players  */
	public void sendBossbar() {
		sendBossbar(UserInfo.getOnlinePlayers(getUsers()));
	}

	/** Send the bossbar to players */
	public void sendBossbar(List<Player> players) {
		// object
		String bossbar = getBossbar();
		if (bossbar != null) {
			// get progression
			String detailedProgression = "/";
			Pair<ActiveBranch, QObject> active = getActivePlayerObject();
			float barProgress = 0f;
			if (active != null && active.getA().getActiveObject().getWaitingTime() <= 0) {// has active object and not in waiting time
				Player leader = getLeader().toPlayer();
				String progressNameSetting = active.getB().getProgressName(leader);
				// secret detail
				if (progressNameSetting == null) {
					detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBARSECRET.getLines().get(0);
				}
				// named
				else {
					ObjectProgression objectProgress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (objectProgress != null) {// has progression
						if (active.getB() instanceof DistanceObject) {// distance object
							DistanceObject distanceObject = (DistanceObject) active.getB();
							detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEBOSSBAR.getLines(
									"{objective_detail_name}", progressNameSetting,
									"{objective_detail_progress}", Utils.round(distanceObject.getDistance(this, active.getA().getAllowedOnlinePlayers(this, active.getB(), leader)))).get(0);
						} else {// regular object
							double percentage = objectProgress.calculatePercentage();
							detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBAR.getLines(
									"{objective_detail_name}", progressNameSetting,
									"{objective_detail_progress}", Utils.round(Math.abs(objectProgress.getCurrent())),
									"{objective_detail_goal}", Utils.round(objectProgress.getGoal()),
									"{objective_detail_percentage}", (int) (percentage)).get(0);
							barProgress = new Double(percentage / 100d).floatValue();
						}
					}
				}
			}

			// send bar
			String bar = new Replacer("{detailed_progression}", detailedProgression, getMessageReplacers(true, true)).apply(bossbar);
			Iterator<Player> iterator = players.iterator();
			while (iterator.hasNext()) {
				QCUser user = QCUser.get(iterator.next());
				if (user == null || !user.isBossbarToggle()) {
					iterator.remove();
				}
			}
			if (!players.isEmpty()) {
				BossBarCompat.sendBossbar(players, bar, 1, barProgress);
			}
		}
	}

	public String getBossbar() {
		Player leader = getLeader().toPlayer();
		String bossbar = getModel().getBossbar(leader);
		return bossbar != null && !Utils.unformat(Utils.format(bossbar.replace(" ", "").replace("\t", ""))).isEmpty() ? bossbar : null;
	}

	public void stopGPS() {
		if (QuestCreator.inst().getIntegrationGPS() != null && getModel().getGpsEnable(getLeader().toPlayer())) {
			QuestCreator.inst().getIntegrationGPS().stopGPS(this);
		}
	}

	public void ensureHasGPS() {
		// no GPS
		if (QuestCreator.inst().getIntegrationGPS() == null) {
			return;
		}
		// not enabled
		Player leader = getLeader().toPlayer();
		Boolean gpsEnable = getModel().getGpsEnable(leader);
		if (!gpsEnable) {
			return;
		}
		// no active object
		Pair<ActiveBranch, QObject> activeObject = getActivePlayerObject();
		CPLocation target = activeObject != null ? activeObject.getB().getLocation() : null;
		if (target == null || !target.canGetClosest()) {
			return;
		}
		// ensure has GPS target
		Location targetLocation = target.getClosestLocationFor(leader, leader);
		if (targetLocation != null) {
			QuestCreator.inst().getIntegrationGPS().ensureHasGPS(this, targetLocation);
		}
	}

	// ----------------------------------------------------------------------
	// Data
	// ----------------------------------------------------------------------

	@Override
	protected final QuestBoard getBoard() {
		return QuestCreator.inst().getData().getQuests();
	}

	@Override
	protected String getDataId() {
		return uuid.toString();
	}

	public static final class QuestJsonData {
		// settings
		public final UUID uuid;
		public final String modelId;
		public final QuestState state;
		public final Long started, lastUpdate, ended, pauseTime;
		public final StartCause startCause;
		public final StopCause stopCause;
		public final Map<UserInfo, QuestUserRole> users;
		// branches and objects
		public final Map<String, ActiveBranch> currentBranches;
		public final Map<UserInfo, Map<String, ActiveBranch>> currentIndividualBranches;
		public final List<FollowedObjectData> followedPath;
		public final Pair<String, String> lastPlayerObject;
		public final Boolean cameraMode;
		// items and mobs
		public final List<String> items;
		public final List<UUID> mobs;
		// base
		public QuestJsonData(Quest quest) {
			this.uuid = quest.uuid;
			this.modelId = quest.modelId;
			this.state = quest.state;
			this.started = quest.started;
			this.lastUpdate = quest.lastUpdate;
			this.ended = quest.ended;
			this.pauseTime = quest.pauseTime;
			this.startCause = quest.startCause;
			this.stopCause = quest.stopCause;
			this.users = quest.users;
			this.currentBranches = quest.currentBranches;
			this.currentIndividualBranches = quest.currentIndividualBranches;
			this.followedPath = quest.followedPath;
			this.lastPlayerObject = quest.lastPlayerObject;
			this.cameraMode = quest.cameraMode;
			this.items = quest.items;
			this.mobs = quest.mobs;
		}
		public QuestJsonData(UUID uuid, String modelId, QuestState state, Long started, Long lastUpdate, Long ended, Long pauseTime, StartCause startCause, StopCause stopCause, Map<UserInfo, QuestUserRole> users, Map<String, ActiveBranch> currentBranches, Map<UserInfo, Map<String, ActiveBranch>> currentIndividualBranches, List<FollowedObjectData> followedPath, Pair<String, String> lastPlayerObject, Boolean cameraMode, List<String> items, List<UUID> mobs) {
			this.uuid = uuid;
			this.modelId = modelId;
			this.state = state;
			this.started = started;
			this.lastUpdate = lastUpdate;
			this.ended = ended;
			this.pauseTime = pauseTime;
			this.startCause = startCause;
			this.stopCause = stopCause;
			this.users = users;
			this.currentBranches = currentBranches;
			this.currentIndividualBranches = currentIndividualBranches;
			this.followedPath = followedPath;
			this.lastPlayerObject = lastPlayerObject;
			this.cameraMode = cameraMode;
			this.items = items;
			this.mobs = mobs;
		}
	}

	@Override
	public final void jsonPull() {
		File file = getBoard().getJsonFile(this);
		if (file.exists()) {
			QuestJsonData data = Utils.loadFromGson(QuestJsonData.class, file, true, QuestCreator.GSON);
			if (data != null) {
				readJsonData(data);
			}
		}
	}

	private void readJsonData(QuestJsonData data) {
		// clear cache
		this.users.clear();
		this.currentBranches.clear();
		this.followedPath.clear();
		this.items.clear();
		this.mobs.clear();
		// replace
		this.modelId = data.modelId;
		this.state = data.state;
		if (data.started != null) this.started = data.started;
		if (data.lastUpdate != null) this.lastUpdate = data.lastUpdate;
		if (data.ended != null) this.ended = data.ended;
		this.startCause = data.startCause;
		if (data.stopCause != null) this.stopCause = data.stopCause;
		if (data.pauseTime != null) this.pauseTime = data.pauseTime;
		if (data.users != null) this.users.putAll(data.users);
		if (data.currentBranches != null) this.currentBranches.putAll(data.currentBranches);
		if (data.currentIndividualBranches != null) this.currentIndividualBranches.putAll(data.currentIndividualBranches);
		if (data.followedPath != null) this.followedPath.addAll(data.followedPath);
		if (data.lastPlayerObject != null) this.lastPlayerObject = data.lastPlayerObject;
		if (data.cameraMode != null) this.cameraMode = data.cameraMode;
		if (data.items != null) this.items.addAll(data.items);
		if (data.mobs != null) this.mobs.addAll(data.mobs);
	}

	@Override
	protected final void jsonPush() {
		if (QuestSaving.ENABLED.equals(getModel().getSaving(getLeader().toPlayer())) && mustSave) {
			File file = getBoard().getJsonFile(this);
			if (Utils.saveToGson(new QuestJsonData(this), file, QuestCreator.GSON)) {
				mustSave = false;
			}
		}
	}

	@Override
	protected final void jsonDelete() {
		File file = getBoard().getJsonFile(this);
		if (file.exists()) {
			file.delete();
		}
	}

	// MySQL
	@Override
	public final void mysqlPull(ResultSet set) throws SQLException {
		QuestJsonData data = QuestCreator.UNPRETTY_GSON.fromJson(set.getString("data"), QuestJsonData.class);
		if (data != null) {
			readJsonData(data);
		}
	}

	@Override
	protected final Query getMySQLPullQuery() {
		return new Query("SELECT * FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?", getDataId());
	}

	@Override
	protected final Query getMySQLPushQuery() {
		if (QuestSaving.ENABLED.equals(getModel().getSaving(getLeader().toPlayer())) && mustSave) {
			mustSave = false;
			return new Query("REPLACE INTO `" + getBoard().getMySQLTable() + "`(`id`,`data`) VALUES(?,?);", getDataId(), QuestCreator.UNPRETTY_GSON.toJson(new QuestJsonData(this)));
		} else {
			return new Query();
		}
	}

	@Override
	protected final Query getMySQLDeleteQuery() {
		return new Query("DELETE FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

}
