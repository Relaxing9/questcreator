package be.pyrrh4.questcreator.data;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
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
import org.bukkit.scheduler.BukkitRunnable;

import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.data.StatisticsBoard;
import be.pyrrh4.pyrcore.lib.data.DataElement;
import be.pyrrh4.pyrcore.lib.data.mysql.Query;
import be.pyrrh4.pyrcore.lib.messenger.Replacer;
import be.pyrrh4.pyrcore.lib.messenger.Text;
import be.pyrrh4.pyrcore.lib.parseable.placeholder.PlaceholderParser;
import be.pyrrh4.pyrcore.lib.util.Pair;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.versioncompat.Compat;
import be.pyrrh4.pyrcore.lib.versioncompat.bossbar.BossBarCompat;
import be.pyrrh4.pyrcore.libs.de.tr7zw.itemnbtapi.NBTEntity;
import be.pyrrh4.pyrcore.libs.de.tr7zw.itemnbtapi.NBTItem;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.api.QuestStopEvent;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.Cooldown;
import be.pyrrh4.questcreator.module.Goto;
import be.pyrrh4.questcreator.module.QuestSaving;
import be.pyrrh4.questcreator.module.QuestState;
import be.pyrrh4.questcreator.module.QuestUserRole;
import be.pyrrh4.questcreator.module.StartCause;
import be.pyrrh4.questcreator.module.StopCause;
import be.pyrrh4.questcreator.module.model.Branch;
import be.pyrrh4.questcreator.module.model.Model;
import be.pyrrh4.questcreator.module.object.DistanceQObject;
import be.pyrrh4.questcreator.module.object.QObject;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.QObjectType.Category;
import be.pyrrh4.questcreator.module.object.type.ObjectDiverge;
import be.pyrrh4.questcreator.module.object.type.server.ObjectServerCheckpointCreate;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.quest.QuestError;
import be.pyrrh4.questcreator.util.FollowedObjectData;
import be.pyrrh4.questcreator.util.QCUtils;
import be.pyrrh4.questcreator.util.QuestHistoryElement;
import be.pyrrh4.questcreator.util.parseable.container.CPLocation;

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
	private long started = -1L, lastUpdate = -1L, ended = -1L;
	private transient boolean mustSave = false;
	private StartCause startCause = null;
	private StopCause stopCause = null;
	private Map<UserInfo, QuestUserRole> users = new HashMap<UserInfo, QuestUserRole>();

	// branches and objects
	private Map<String, BranchProgression> currentBranches = new HashMap<String, BranchProgression>();
	private List<FollowedObjectData> followedPath = new ArrayList<FollowedObjectData>();
	private Pair<String, String> lastPlayerObject = new Pair<String, String>(null, null);
	private boolean cameraMode = false;

	// items and mobs
	private List<String> items = new ArrayList<String>();
	private List<UUID> mobs = new ArrayList<UUID>();

	// transient
	private transient Pair<String, String> lastGps = null;
	private transient Model model = null;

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

	// get
	/**
	 * @return the quest unique id
	 */
	public UUID getUniqueId() {
		return uuid;
	}

	/**
	 * @return the quest model
	 * @throws QuestError if the model doesn't exist anymore
	 */
	public Model getModel() {
		if (model == null) {
			this.model = QuestCreator.inst().getModuleManager().getModel(modelId);
		}
		if (model == null) {
			stop(StopCause.INVALID_MODEL, false, false, false);
			throw new QuestError("Could not find model " + modelId + ", stopped quest.");
		}
		return model;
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
		}
		return lastPlayerObject;
	}

	/** @return a pair containing the active object (branch, object), or null if none */
	public Pair<BranchProgression, QObject> getActivePlayerObject() {
		Player leader = getLeader().getPlayer();
		// last progressed
		Pair<String, String> last = getLastPlayerObject();
		if (last.getA() != null && last.getB() != null) {
			BranchProgression branch = getCurrentBranch(last.getA());
			if (!branch.isEnded()) {
				QObject object = getValidBranchObject(branch.getBranchId(), last.getB());
				ObjectProgression progress = branch.getActiveObject().getObjectProgression().get(object.getId());
				if (progress != null && !progress.isComplete()) {
					return new Pair<BranchProgression, QObject>(branch, object);
				}
			}
		}
		// new
		for (BranchProgression branch : currentBranches.values()) {
			if (!branch.isEnded()) {
				for (String objectId : branch.getActiveObject().getObjectsIds()) {
					if (!branch.getActiveObject().getObjectProgression().get(objectId).isComplete()) {
						QObject object = getValidBranchObject(branch.getBranchId(), objectId);
						if (object.getProgressName(leader) != null && object.getType().isPlayerRunObject()) {
							return new Pair<BranchProgression, QObject>(branch, object);
						}
					}
				}
			}
		}
		// new, but secret
		for (BranchProgression branch : currentBranches.values()) {
			if (!branch.isEnded()) {
				for (String objectId : branch.getActiveObject().getObjectsIds()) {
					if (!branch.getActiveObject().getObjectProgression().get(objectId).isComplete()) {
						QObject object = getValidBranchObject(branch.getBranchId(), objectId);
						if (object.getType().isPlayerRunObject()) {
							return new Pair<BranchProgression, QObject>(branch, object);
						}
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
				else if (distance > 0.2D) {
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
			NBTItem nbt = new NBTItem(item);
			if (!nbt.hasKey(QCUtils.NBT_TAG_QUEST)) {
				nbt.setString(QCUtils.NBT_TAG_QUEST, uuid.toString());
				return nbt.getItem();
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
			Player leader = getLeader().getPlayer();
			for (Branch branch : getModel().getBranches().getElements().values()) {
				if (branch.getStartsDirectly(leader)) {
					BranchProgression activeBranch = new BranchProgression(this, branch);
					activeBranch.initializeActiveObject(branch.getStartsAt(leader));
					currentBranches.put(branch.getId(), activeBranch);
					QuestCreator.inst().advancedDebug("Started branch " + activeBranch.getBranchId() + " in quest " + modelId + " (leader " + getLeader().toStringName() + ")");
				}
			}
			// scoreboard
			for (Player player : UserInfo.getOnlinePlayers(getUsers())) {
				QuestCreator.inst().getQuestManager().updateScoreboard(player);
			}
		}
	}

	// ------------------------------------------------------------
	// Check
	// ------------------------------------------------------------

	private class BranchCallResult {
		private boolean questEnd;
		private CallResult result;
	}

	private BranchCallResult checkBranch(BranchProgression activeBranch, Event event, Player player, Player parser) {
		// check branch
		BranchCallResult branchResult = new BranchCallResult();
		branchResult.result = activeBranch.check(event, player);
		// progress
		if (branchResult.result.isAtLeast(CallResult.PROGRESS)) {
			// log
			QuestCreator.inst().advancedDebug("Checking " + (event == null ? "timer" : "event " + event.getClass().getSimpleName()) + " for branch " + activeBranch.getBranchId() + " (objects " + activeBranch.getActiveObject().getObjectId() + ") in quest " + modelId + " (leader " + getLeader().toStringName() + ") : " + branchResult.result.toString());
			// branch has completed current objects
			if (branchResult.result.equals(CallResult.COMPLETE)) {
				// post message and sound
				QObject object = getValidBranchObject(activeBranch.getBranchId(), activeBranch.getActiveObject().getObjectId());
				object.postMessageSound(this);
				// apply goto
				Goto objectGoto = activeBranch.getActiveObject().getCustomGoto() != null ? activeBranch.getActiveObject().getCustomGoto() : object.getGoto(parser);
				ApplyGotoResult gotoResult = objectGoto == null || objectGoto.getType() == null || objectGoto.getType().equals(Goto.Type.NONE) ?
						ApplyGotoResult.NONE : applyGoto(activeBranch, objectGoto);
				// quest end
				if (gotoResult.equals(ApplyGotoResult.END)) {
					branchResult.questEnd = true;
				}
				// branch end
				else if (gotoResult.equals(ApplyGotoResult.BRANCH) || gotoResult.equals(ApplyGotoResult.NONE)) {
					activeBranch.end();
				}
				// object : keep going if it's a timer call
				else if (gotoResult.equals(ApplyGotoResult.OBJECT) && event == null && player == null) {
					BranchCallResult subBranchResult = checkBranch(activeBranch, event, player, parser);
					if (subBranchResult.questEnd) {
						branchResult.questEnd = true;
					}
				}
			}
		}
		// return result
		return branchResult;
	}

	/**
	 * @param event the event to check (or null)
	 * @param player the player from the event (or null if null event)
	 * @param actions the current amount of actions applied
	 * @return a result depending on the actions applied
	 */
	public CheckResult check(Event event, Player player) {
		// quest is not active
		if (!getState().isActive()) {
			return CheckResult.NONE;
		}

		// quest is active but shouldn't be
		for (UserInfo user : users.keySet()) {
			if (user.getPlayer() == null || !user.isCurrentProfile()) {
				pauseQuest();
				return CheckResult.PAUSED;
			}
		}

		// took too much time
		Player leader = getLeader().getPlayer();
		int maxMinutes = getModel().getTimeLimit(leader);
		if (maxMinutes > 0 && System.currentTimeMillis() - started > (long) (maxMinutes * 60 * 1000)) {
			stop(StopCause.TIME_LIMIT, false, true, false);
			return CheckResult.STOPPED;
		}

		// check branches
		int progressedBranches = 0;
		for (BranchProgression activeBranch : Utils.asList(currentBranches.values())) {
			if (!activeBranch.isEnded()) {
				// check branch
				BranchCallResult result = checkBranch(activeBranch, event, player, leader);
				// quest end
				if (result.questEnd) {
					return CheckResult.STOPPED;
				}
				// at least progressed, so increment
				if (result.result.isAtLeast(CallResult.PROGRESS)) {
					progressedBranches++;
				}
				// end branch if no running objects
				if (activeBranch.getActiveObject().getObjectsIds().isEmpty()) {
					QuestCreator.inst().error("Branch " + activeBranch.getBranchId() + " of quest " + modelId + " has no active objects, ending it (INVALID)");
					activeBranch.end();
				}
			}
		}

		// end if no running branches
		if (currentBranches.isEmpty()) {
			stop(StopCause.INVALID_NO_BRANCHES, false, false, true);
			QuestCreator.inst().error("Quest with model " + modelId + " has no active branches, ending quest (INVALID)");
			return CheckResult.STOPPED;
		}

		// are all mandatory branches ended ?
		int mandatoryBranches = 0, mandatoryBranchesEnded = 0;
		for (BranchProgression branch : currentBranches.values()) {
			Boolean mandatory = branch.getBranch().getMandatory(leader);
			if (mandatory != null && mandatory) {
				mandatoryBranches++;
				if (branch.isEnded()) mandatoryBranchesEnded++;
			}
		}
		if (mandatoryBranches > 0 && mandatoryBranchesEnded >= mandatoryBranches) {
			stop(StopCause.END_SUCCESS, true, true, false);
			return CheckResult.STOPPED;
		}

		// update gps (only on timer calls)
		Boolean gpsEnable = getModel().getGpsEnable(leader);
		if (event == null && gpsEnable != null && gpsEnable && QuestCreator.inst().getIntegrationGPS() != null) {
			Pair<BranchProgression, QObject> gpsObj = getActivePlayerObject();
			CPLocation locSetting = gpsObj.getB().getLocation();
			if (gpsObj != null && locSetting != null) {
				Location center = locSetting.getClosestLocationFor(leader, leader);
				// create GPS
				if (center != null && (lastGps == null || (!lastGps.getA().equals(gpsObj.getA().getBranchId()) || !lastGps.getB().equals(gpsObj.getB().getId())))) {
					QuestCreator.inst().getIntegrationGPS().setTarget(UserInfo.getOnlinePlayers(users.keySet()), center);
					lastGps = new Pair<String, String>(gpsObj.getA().getBranchId(), gpsObj.getB().getId());
				}
				// ensure is valid for everyone
				for (Player pl : UserInfo.getOnlinePlayers(users.keySet())) {
					if (!QuestCreator.inst().getIntegrationGPS().isActive(pl) && !locSetting.isValid(pl, leader)) {
						QuestCreator.inst().getIntegrationGPS().setTarget(pl, center);// TODO per player gps
					}
				}
			} else {
				QuestCreator.inst().getIntegrationGPS().stop(UserInfo.getOnlinePlayers(users.keySet()));
				lastGps = null;
			}
		}

		// update bar (only on timer calls)
		/*if (event == null || progressedBranches > 0) {
			sendActionbar();
		}*/

		// save
		if (progressedBranches > 0) {
			this.mustSave();
			return CheckResult.PROGRESSED;
		}

		// none
		return CheckResult.NONE;
	}

	private enum ApplyGotoResult {

		END,
		OBJECT,
		BRANCH,
		NONE;

	}

	private ApplyGotoResult applyGoto(BranchProgression activeBranch, Goto objectGoto) {
		if (objectGoto != null) {
			// goes to object
			Player leader = getLeader().getPlayer();
			if (objectGoto.getType().equals(Goto.Type.OBJECT)) {
				// check for chance
				QObject nextObj = getValidBranchObject(activeBranch.getBranchId(), objectGoto.getSetting());
				// if unlucky, we skip and apply goto of this object
				Integer chance = nextObj.getChance(leader);
				if (chance != null && chance >= 0 && chance <= 100 && Utils.random(0, 100) > chance) {
					QuestCreator.inst().advancedDebug("GOTO object " + nextObj.getId() + " of branch " + activeBranch.getBranchId() + " in quest " + modelId + " (leader " + getLeader().toStringName() + ") : no chance, so skip it and apply GOTO instantly");
					return applyGoto(activeBranch, nextObj.getGoto(leader));
				}
				// initialize next object and continue
				QuestCreator.inst().advancedDebug("GOTO object " + nextObj.getId() + " of branch " + activeBranch.getBranchId() + " in quest " + modelId + " (leader " + getLeader().toStringName() + ")");
				activeBranch.initializeActiveObject(nextObj.getId());
				return ApplyGotoResult.OBJECT;
			}
			// goes to branch
			if (objectGoto.getType().equals(Goto.Type.BRANCH)) {
				String branchId = objectGoto.getSetting();
				if (!getCurrentBranchesIds().contains(branchId)) {
					QuestCreator.inst().advancedDebug("Starting branch " + branchId + " in quest " + getModel().getId() + " (leader " + getLeader().toStringName() + ")");
					Branch newBranch = getValidBranch(branchId);
					BranchProgression newBranchProgress = new BranchProgression(this, newBranch);
					newBranchProgress.initializeActiveObject(newBranch.getStartsAt(leader));
					setCurrentBranch(newBranchProgress);
				}
				return ApplyGotoResult.BRANCH;
			}
			// goes to quest end, stop and return
			else if (objectGoto.getType().equals(Goto.Type.QUEST_SUCCESS)) {
				stop(StopCause.END_SUCCESS, true, true, false);
				return ApplyGotoResult.END;
			} else if (objectGoto.getType().equals(Goto.Type.QUEST_FAIL)) {
				stop(StopCause.END_FAIL, false, true, false);
				return ApplyGotoResult.END;
			}
		}
		// none
		return ApplyGotoResult.NONE;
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
		if (branch == null) {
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
		if (object == null) {
			stop(StopCause.INVALID_OBJECT, false, false, false);
			throw new QuestError("Could not find object with id " + objectId + " for branch " + branchId + " for quest with model " + modelId + ", stopped quest");
		}
		return object;
	}

	/**
	 * @param branchId the branch id
	 * @return an active branch
	 */
	public BranchProgression getCurrentBranch(String branchId) {
		return currentBranches.get(branchId);
	}

	/**
	 * @return a list containing the ids of the current branches
	 */
	public List<String> getCurrentBranchesIds() {
		return Utils.asList(currentBranches.keySet());
	}

	public void setCurrentBranch(BranchProgression branch) {
		currentBranches.put(branch.getBranchId(), branch);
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

		// log
		QuestCreator.inst().advancedDebug("Paused quest " + uuid + " (model " + modelId + ")");

		// save
		QuestSaving saving = getModel().getSaving(getLeader().getPlayer());
		return saving == null || saving.equals(QuestSaving.PLAYER_EPHEMERIAL) ? PauseResult.MUST_DELETE : PauseResult.MUST_SAVE;
	}

	/**
	 * Resume the quest
	 * @return true if the quest was resumed and must be saved
	 */
	public boolean resumeQuest() {
		// can't resume because everybody is not online
		for (UserInfo user : users.keySet()) {
			if (user.getPlayer() == null) {
				QCLocale.MSG_QUESTCREATOR_CANTRESUMECOOP.send(UserInfo.getOnlinePlayers(users.keySet()), "{player}", user.getOfflinePlayer().getName(), getMessageReplacers(false, false));
				return false;
			}
		}

		// state
		this.state = QuestState.RUNNING;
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
		Player leader = getLeader().getPlayer();
		List<BranchProgression> checkpointBranches = new ArrayList<BranchProgression>();
		for (final BranchProgression activeBranch : currentBranches.values()) {
			// ended
			if (activeBranch.isEnded()) {
				continue;
			}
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
		for (BranchProgression activeBranch : checkpointBranches) {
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
					activeBranch.end();
				}
			}
		}

		// log
		QuestCreator.inst().advancedDebug("Resumed quest " + uuid + " (model " + modelId + ")");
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
		stopping = true;

		// camera mode settings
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

		// post objects
		if (executePostObjects) {
			try {
				if (succeed) {
					for (QObject object : getModel().getSuccessObjects().getElements().values()) {
						runPostObject(object, "Couldn't execute success object " + object.getId() + " for quest " + getModel().getId());
					}
				} else {
					for (QObject object : getModel().getFailObjects().getElements().values()) {
						runPostObject(object, "Couldn't execute fail object " + object.getId() + " for quest " + getModel().getId());
					}
				}
			} catch (Throwable exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Couldn't execute " + (succeed ? "success" : "fail") + " objects for quest " + getModel().getId());
			}
		}

		// cancel objects
		if (executeCancelObjects) {
			try {
				for (QObject object : getModel().getCancelObjects().getElements().values()) {
					runPostObject(object, "Couldn't execute cancel object " + object.getId() + " for quest " + getModel().getId());
				}
			} catch (Throwable exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Couldn't execute cancel objects for quest " + getModel().getId());
			}
		}

		// assign stopped state
		this.state = QuestState.ENDED;
		this.ended = System.currentTimeMillis();
		this.stopCause = stopCause;

		// stop gps
		Player leader = getLeader().getPlayer();
		Boolean gpsEnable = getModel().getGpsEnable(leader);
		if (gpsEnable != null && gpsEnable && QuestCreator.inst().getIntegrationGPS() != null) {
			QuestCreator.inst().getIntegrationGPS().stop(UserInfo.getOnlinePlayers(users.keySet()));
		}

		// get cooldown
		Cooldown cooldown = getModel().getCooldown(leader);
		boolean cooldownLeaderOnly = getModel().getCooldownForLeaderOnly(leader);
		long cooldownMillis = -1L;
		if (cooldown != null) {
			if (cooldown.getType().equals(Cooldown.Type.ENABLED) || (cooldown.getType().equals(Cooldown.Type.ENABLED_SUCCESS) && succeed)) {
				cooldownMillis = Utils.getMinutesInMillis(Integer.parseInt(PlaceholderParser.parseAll(leader, cooldown.getSetting())));
			}
		}

		// players
		boolean completeLeaderOnly = getModel().getCompleteForLeaderOnly(leader);
		for (UserInfo user : users.keySet()) {
			QCUser qcUser = QCUser.get(user);
			if (qcUser != null) {
				// cooldown
				boolean userIsLeader = user.equals(getLeader());
				if (cooldownMillis > -1L && (cooldownLeaderOnly ? userIsLeader : true)) {
					qcUser.setCooldownEnd(modelId, System.currentTimeMillis() + cooldownMillis);
				}
				// succeed, so set completed
				if (succeed && (completeLeaderOnly ? userIsLeader : true)) {
					qcUser.addQuestHistory(new QuestHistoryElement(uuid, modelId, followedPath, started, lastUpdate, ended, startCause, stopCause));
				}
			}

			// message
			Player player = user.getPlayer();
			if (player != null && getModel().getSendStatusMessage(leader)) {
				if (succeed) {
					QCLocale.MSG_QUESTCREATOR_QUESTENDSUCCESS.send(player, "{quest}", getModel().getName(player));
				} else {
					Integer timeLimit = getModel().getTimeLimit(player);
					if (stopCause.equals(StopCause.TIME_LIMIT)) {
						QCLocale.MSG_QUESTCREATOR_QUESTENDMAXTIME.send(player, "{quest}", getModel().getName(player), "{time}", Utils.formatDurationSeconds(timeLimit * 60));
					} else {
						QCLocale.MSG_QUESTCREATOR_QUESTEND.send(player, "{quest}", getModel().getName(player));
					}
				}
			}

			// stats
			String stat = succeed ?
					"questcreator_" + (users.size() > 1 ? "coop_" : "") + "quests_ended"
					: (stopCause.equals(StopCause.END_FAIL) ? "questcreator_" + (users.size() > 1 ? "coop_" : "") + "quests_failed" : null);
			if (stat != null) {
				StatisticsBoard stats = PyrCore.inst().getData().getStatistics();
				stats.set(stat, player.getUniqueId(), stats.get(stat, player.getUniqueId()) + 1);
			}

			// scoreboard
			QuestCreator.inst().getQuestManager().updateScoreboard(player);
		}

		// remove quest
		QuestCreator.inst().getData().getQuests().delete(this.getUniqueId());

		// update queues
		QuestCreator.inst().getData().getQuestQueue().startQuestQueues();

		// event
		Bukkit.getPluginManager().callEvent(new QuestStopEvent(this, succeed));

		// log
		Set<UserInfo> coop = getCoopUsers();
		QuestCreator.inst().advancedDebug("Stopped quest " + model.getName(leader) + " for leader " + getLeader().toStringName() + (coop != null && !coop.isEmpty() ? " and " + coop.size() + " coop players" + Utils.getPlural(coop.size()): "") + " (" + stopCause.toString() + ")");
	}

	private void runPostObject(QObject object, String errorLog) {
		try {
			if (object.getType().getCategory().equals(Category.SERVER)) {
				object.progress(this, null, new ObjectProgression(this), null, null);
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
		for (UserInfo us : users.keySet()) {
			if (us.equals(user)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @return true if one of the specified users is in this quest
	 */
	public boolean isAtLeastOneUser(List<UserInfo> usrs) {
		for (UserInfo us : users.keySet()) {
			for (UserInfo u : usrs) {
				if (us.equals(u)) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * @return true if the user has the specified role
	 */
	public boolean hasRole(UserInfo user, QuestUserRole role) {
		for (UserInfo us : users.keySet()) {
			if (us.equals(user)) {
				return users.get(us).equals(role);
			}
		}
		return false;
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
		Player leader = getLeader().getPlayer();

		// variables
		if (includeVariables && leader.isOnline()) {
			QCUser user = QCUser.get(leader.getPlayer());
			for (String variable : user.getVariables()) {
				replacers.add("{variable:" + variable + "}");
				replacers.add(user.getVariable(variable));
			}
		}

		// progression
		if (includeProgression) {
			String currentObjectiveName = null;
			String currentObjectiveProgress = null;
			String currentObjectiveGoal = null;
			// get progression
			Pair<BranchProgression, QObject> active = getActivePlayerObject();
			if (active != null && System.currentTimeMillis() >= active.getA().getActiveObject().getWaitingTimeEnd()) {// has active object and not in waiting time
				currentObjectiveName = active.getB().getProgressName(leader);
				// named details
				if (currentObjectiveName != null) {
					ObjectProgression objectProgress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (objectProgress != null) {// has progression
						if (active.getB() instanceof DistanceQObject) {// distance object
							DistanceQObject distanceObject = (DistanceQObject) active.getB();
							currentObjectiveProgress = Utils.round(distanceObject.getDistance(this));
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
		String modelName = getModel().getName(leader);
		replacers.add("{quest}");
		replacers.add(modelName);
		replacers.add("{name}");
		replacers.add(modelName);
		replacers.add("{player}");
		replacers.add(leader.getName());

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
		Player leader = getLeader().getPlayer();
		int count = -1;
		for (BranchProgression activeBranch : currentBranches.values()) {
			// ended
			if (activeBranch.isEnded() && !admin) {
				continue;
			}
			// branch name
			if (++count > 0) detailedProgression.add("");
			Branch branch = getValidBranch(activeBranch.getBranchId());
			String branchNameSetting = branch.getName(leader);
			List<String> branchName = branchNameSetting == null && !admin ? QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAMESECRET.getLines() : QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_BRANCHNAME.getLines("{branch_name}", (branchNameSetting == null ? "Branch '" + branch.getId() + "'" : branchNameSetting) + (activeBranch.isEnded() ? " §c(ENDED)" : ""));
			if (!Utils.isContentEmpty(branchName)) detailedProgression.addAll(branchName);
			// objects progress
			for (String objectId : activeBranch.getActiveObject().getObjectsIds()) {
				QObject object = getValidBranchObject(branch.getId(), objectId);
				// object name and progress
				String progressNameSetting = object.getProgressName(leader);
				if (progressNameSetting == null && !admin) {
					detailedProgression.addAll(QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTSECRET.getLines());
				} else {
					if (object instanceof DistanceQObject) {
						DistanceQObject distanceObject = (DistanceQObject) object;
						Text msg = scoreboard ? QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCESCOREBOARD : QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCE;
						List<String> progressName = Utils.separateSentence(progressNameSetting == null ? object.getType().getId() : progressNameSetting, QuestCreator.inst().getConfiguration().getInt("progress_name_line_length_limit", 50), msg.getLine().substring(0, msg.getLine().indexOf('{')));
						detailedProgression.addAll(msg.getLines(
								"{objective_detail_name}", progressName,
								"{objective_detail_progress}", Utils.round(distanceObject.getDistance(this))));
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
			Pair<BranchProgression, QObject> active = getActivePlayerObject();
			if (active != null && System.currentTimeMillis() >= active.getA().getActiveObject().getWaitingTimeEnd()) {// has active object and not in waiting time
				Player leader = getLeader().getPlayer();
				String progressNameSetting = active.getB().getProgressName(leader);
				// secret detail
				if (progressNameSetting == null) {
					detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTACTIONBARSECRET.getLines().get(0);
				}
				// named
				else {
					ObjectProgression objectProgress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (objectProgress != null) {// has progression
						if (active.getB() instanceof DistanceQObject) {// distance object
							DistanceQObject distanceObject = (DistanceQObject) active.getB();
							detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEACTIONBAR.getLines(
									"{objective_detail_name}", progressNameSetting,
									"{objective_detail_progress}", Utils.round(distanceObject.getDistance(this))).get(0);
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
				Compat.INSTANCE.sendActionBar(pl, bar);
			}
		}
	}

	public String getActionbar() {
		Player leader = getLeader().getPlayer();
		String actionbar = getModel().getActionbar(leader);
		return actionbar != null && !Utils.unformat(actionbar.replace(" ", "")).isEmpty() ? actionbar : null;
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
			Pair<BranchProgression, QObject> active = getActivePlayerObject();
			float barProgress = 0f;
			if (active != null && System.currentTimeMillis() >= active.getA().getActiveObject().getWaitingTimeEnd()) {// has active object and not in waiting time
				Player leader = getLeader().getPlayer();
				String progressNameSetting = active.getB().getProgressName(leader);
				// secret detail
				if (progressNameSetting == null) {
					detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTBOSSBARSECRET.getLines().get(0);
				}
				// named
				else {
					ObjectProgression objectProgress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (objectProgress != null) {// has progression
						if (active.getB() instanceof DistanceQObject) {// distance object
							DistanceQObject distanceObject = (DistanceQObject) active.getB();
							detailedProgression = QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_OBJECTDISTANCEBOSSBAR.getLines(
									"{objective_detail_name}", progressNameSetting,
									"{objective_detail_progress}", Utils.round(distanceObject.getDistance(this))).get(0);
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
			BossBarCompat.sendBossbar(players, bar, 1, barProgress);
		}
	}

	public String getBossbar() {
		Player leader = getLeader().getPlayer();
		String bossbar = getModel().getBossbar(leader);
		return bossbar != null && !Utils.unformat(bossbar.replace(" ", "")).isEmpty() ? bossbar : null;
	}

	public static enum CheckResult {

		NONE,
		PROGRESSED,
		PAUSED,
		STOPPED;

		public boolean isAtLeast(CheckResult other) {
			return ordinal() >= other.ordinal();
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

	private static final class JsonData {
		// settings
		private final String modelId;
		private final QuestState state;
		private final long started, lastUpdate, ended;
		private final StartCause startCause;
		private final StopCause stopCause;
		private final Map<UserInfo, QuestUserRole> users;
		// branches and objects
		private final Map<String, BranchProgression> currentBranches;
		private final List<FollowedObjectData> followedPath;
		private final Pair<String, String> lastPlayerObject;
		@Deprecated private final Pair<String, String> lastProgressedObject = null; // TODO : remove this 
		private final boolean cameraMode;
		// items and mobs
		private final List<String> items;
		private final List<UUID> mobs;
		// base
		private JsonData(Quest quest) {
			this.modelId = quest.modelId;
			this.state = quest.state;
			this.started = quest.started;
			this.lastUpdate = quest.lastUpdate;
			this.ended = quest.ended;
			this.startCause = quest.startCause;
			this.stopCause = quest.stopCause;
			this.users = quest.users;
			this.currentBranches = quest.currentBranches;
			this.followedPath = quest.followedPath;
			this.lastPlayerObject = quest.lastPlayerObject;
			this.cameraMode = quest.cameraMode;
			this.items = quest.items;
			this.mobs = quest.mobs;
		}
	}

	protected final void jsonPull() {
		File file = getBoard().getJsonFile(this);
		if (file.exists()) {
			JsonData data = Utils.loadFromGson(JsonData.class, file, true, QuestCreator.GSON);
			if (data != null) {
				// clear cache
				this.users.clear();
				this.currentBranches.clear();
				this.followedPath.clear();
				this.items.clear();
				this.mobs.clear();
				// replace
				this.modelId = data.modelId;
				this.state = data.state;
				this.started = data.started;
				this.lastUpdate = data.lastUpdate;
				this.ended = data.ended;
				this.startCause = data.startCause;
				this.stopCause = data.stopCause;
				this.users.putAll(data.users);
				this.currentBranches.putAll(data.currentBranches);
				this.followedPath.addAll(data.followedPath);
				this.lastPlayerObject = data.lastPlayerObject != null ? data.lastPlayerObject.clone() : null;
				if (data.lastProgressedObject != null) this.lastPlayerObject = data.lastProgressedObject.clone();
				this.cameraMode = data.cameraMode;
				this.items.addAll(data.items);
				this.mobs.addAll(data.mobs);
			}
		}
	}

	protected final void jsonPush() {
		QuestSaving saving = getModel().getSaving(getLeader().getPlayer());
		if (saving != null && saving.equals(QuestSaving.ENABLED) && mustSave) {
			File file = getBoard().getJsonFile(this);
			if (Utils.saveToGson(new JsonData(this), file, QuestCreator.GSON)) {
				mustSave = false;
			}
		}
	}

	protected final void jsonDelete() {
		File file = getBoard().getJsonFile(this);
		if (file.exists()) {
			file.delete();
		}
	}

	// MySQL
	protected final void mysqlPull(ResultSet set) throws SQLException {
		JsonData data = PyrCore.UNPRETTY_GSON.fromJson(set.getString("data"), JsonData.class);
		// clear cache
		this.users.clear();
		this.currentBranches.clear();
		this.followedPath.clear();
		this.items.clear();
		this.mobs.clear();
		// replace
		this.modelId = data.modelId;
		this.state = data.state;
		this.started = data.started;
		this.lastUpdate = data.lastUpdate;
		this.ended = data.ended;
		this.startCause = data.startCause;
		this.stopCause = data.stopCause;
		this.users.putAll(data.users);
		this.currentBranches.putAll(data.currentBranches);
		this.followedPath.addAll(data.followedPath);
		this.lastPlayerObject = data.lastPlayerObject != null ? data.lastPlayerObject.clone() : null;
		if (data.lastProgressedObject != null) this.lastPlayerObject = data.lastProgressedObject.clone();
		this.cameraMode = data.cameraMode;
		this.items.addAll(data.items);
		this.mobs.addAll(data.mobs);
	}

	protected final Query getMySQLPullQuery() {
		return new Query("SELECT * FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?", getDataId());
	}

	protected final Query getMySQLPushQuery() {
		QuestSaving saving = getModel().getSaving(getLeader().getPlayer());
		if (saving != null && saving.equals(QuestSaving.ENABLED) && mustSave) {
			mustSave = false;
			return new Query("REPLACE INTO `" + getBoard().getMySQLTable() + "`(`id`,`data`) VALUES(?,?);", getDataId(), PyrCore.UNPRETTY_GSON.toJson(new JsonData(this)));
		} else {
			return new Query();
		}
	}

	protected final Query getMySQLDeleteQuery() {
		return new Query("DELETE FROM `" + getBoard().getMySQLTable() + "` WHERE `id`=?;", getDataId());
	}

}
