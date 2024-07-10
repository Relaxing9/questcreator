package com.guillaumevdn.questcreator.lib.quest;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.gcore.lib.concurrency.AtomicRef;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.entity.EntityUtils;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.wrapper.WrapperBoolean;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.checkpoint.Checkpoint;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimer;
import com.guillaumevdn.questcreator.lib.quest.call.ProgressLock;

/**
 * @author GuillaumeVDN
 */
public abstract class AbstractQuest implements Replacer {

	// ----- Each field here is immutable and is either synchronized (list) or atomic

	// ----- identity
	private final UUID uuid;
	private final String modelId;
	private final long started;

	// ----- data
	private final RWLowerCaseHashMap<Branch> branches;
	private final RWLowerCaseHashMap<String> modelVariables;

	private final QuestPath path;
	private final AtomicRef<Checkpoint> checkpoint;
	private final AtomicRef<Boolean> cameraMode;
	private final RWHashMap<UUID, PreCameraModeData> preCameraModeData;
	private final RWHashSet<UUID> linkedEntities;

	// ----- runtime

	/*
	 * Restricts access to quest progression to a single thread at a time. Other fields or data of this quest can still be
	 * accessed and potentially modified by multiple threads, but those use their own locks. This one is only for quest
	 * progression, to avoid weird behavior like two threads applying goto's simultaneously. Two threads should only ever
	 * access this lock, the main thread and the async quests thread. The main thread is prioritized.
	 */
	public final ProgressLock progressLock = new ProgressLock();

	/*
	 * Controls which timer thread will be able to progress the quest. Will be set to sync if any of the active objects
	 * should be progressed synchronously, async otherwise. Will be forced to true if any 'async' exception occur during an
	 * async progression.
	 */
	public final AtomicRef<Boolean> nextProgressSync = AtomicRef.of(false);

	// ----- constructor
	protected AbstractQuest(String modelId) {
		this(UUID.randomUUID(), modelId, System.currentTimeMillis(), new RWLowerCaseHashMap<>(10, 1f), new RWLowerCaseHashMap<>(10, 1f), new QuestPath(), null,
				false, new RWHashMap<>(10, 1f), new RWHashSet<>(5), false);
	}

	protected AbstractQuest(UUID uuid, String modelId, long started, RWLowerCaseHashMap<Branch> branches, RWLowerCaseHashMap<String> modelVariables,
			QuestPath path, Checkpoint checkpoint, boolean cameraMode, RWHashMap<UUID, PreCameraModeData> preCameraModeData, RWHashSet<UUID> linkedEntities,
			boolean fromDataLoad) {
		this.uuid = uuid;
		this.modelId = modelId;
		this.started = started;
		this.branches = branches;
		if (fromDataLoad && branches.isEmpty()) {
			fastFail(QuestStopCause.INVALID_NO_BRANCHES, "set empty branches on load from data");
		}
		this.modelVariables = modelVariables;
		this.path = path;
		this.checkpoint = AtomicRef.of(checkpoint);
		this.cameraMode = AtomicRef.of(cameraMode);
		this.preCameraModeData = preCameraModeData;
		this.linkedEntities = linkedEntities;
	}

	// ----- get
	public final UUID getUniqueId() {
		return uuid;
	}

	public final String getModelId() {
		return modelId;
	}

	public abstract AbstractElementModel getModel();

	public final long getStarted() {
		return started;
	}

	@Nullable
	public final Branch getBranch(String id) {
		return branches.get(id);
	}

	public void iterateBranches(BiConsumer<String, Branch> consumer) {
		branches.forEach(consumer);
	}

	public int countBranches() {
		return branches.size();
	}

	public List<Branch> shallowCopyBranches() {
		return branches.copyValues();
	}

	public <R> R branchesStreamResult(Function<Stream<Branch>, R> operator) {
		return branches.streamResultValues(operator);
	}

	public final Checkpoint getCheckpoint() {
		return checkpoint.get();
	}

	public final boolean isCameraMode() {
		return cameraMode.get();
	}

	public final RWHashMap<UUID, PreCameraModeData> getPreCameraModeData() {
		return preCameraModeData;
	}

	public final QuestPath getPath() {
		return path;
	}

	public final boolean isItemLinked(ItemStack item) {
		try {
			NBTItem nbtItem = new NBTItem(item);
			if (nbtItem.hasKey(QuestUtils.NBT_TAG_QUEST)) {
				return nbtItem.getString(QuestUtils.NBT_TAG_QUEST).equals(uuid.toString());
			}
		} catch (Throwable ignored) {
		}
		return false;
	}

	public final boolean isMobLinked(Entity entity) {
		return linkedEntities.contains(entity.getUniqueId());
	}

	public final RWHashSet<UUID> getLinkedMobsUUIDs() {
		return linkedEntities;
	}

	public final List<Entity> getLinkedMobs() {
		return linkedEntities.streamResult(str -> str.map(uuid -> EntityUtils.getEntityByUUID(uuid)).filter(ent -> ent != null).collect(Collectors.toList()));
	}

	public void iterateModelVariables(BiConsumer<String, String> consumer) {
		modelVariables.forEach(consumer);
	}

	public Set<String> copyModelVariables() {
		return modelVariables.copyKeys();
	}

	public boolean hasModelVariable(String variable) {
		return modelVariables.containsKey(variable);
	}

	public String getModelVariable(String variable) {
		String value = modelVariables.get(variable);
		return value != null ? value : ConfigQC.defaultVariables.getOrDefault(variable, "0");
	}

	public double getModelVariableAsDouble(String variable) {
		Double value = NumberUtils.doubleOrNull(getModelVariable(variable));
		return value != null ? value : 0d;
	}

	// ----- set
	public final void setBranch(Branch branch) {
		branches.put(branch.getBranchId(), branch);
		WorkerQC.inst().refreshQuestToProcess(this);
		setToSave();
	}

	public final void removeBranch(Branch branch) {
		if (branches.remove(branch.getBranchId(), branch)) {
			if (branches.isEmpty()) {
				fastFail(QuestStopCause.INVALID_NO_BRANCHES, "set empty branches");
			}
			WorkerQC.inst().refreshQuestToProcess(this);
			setToSave();
		}
	}

	public final void replaceBranches(Map<String, Branch> newBranches) {
		this.branches.clear();
		this.branches.putAll(newBranches);
		if (newBranches.isEmpty()) {
			fastFail(QuestStopCause.INVALID_NO_BRANCHES, "set empty branches");
		}
		WorkerQC.inst().refreshQuestToProcess(this);
		setToSave();
	}

	public void setModelVariable(String variable, String value) {
		if (value == null) {
			deleteModelVariable(variable);
		} else if (modelVariables.replaceIfNot(variable, value)) {
			setToSave();
		}
	}

	public void deleteModelVariable(String variable) {
		if (modelVariables.remove(variable) != null) {
			setToSave();
		}
	}

	public void clearModelVariables() {
		modelVariables.clear();
		setToSave();
	}

	public void setCheckpoint(Checkpoint checkpoint) {
		this.checkpoint.set(checkpoint);
		setToSave();
	}

	public void setCameraMode(boolean cameraMode) {
		this.cameraMode.set(cameraMode);
		setToSave();
	}

	public void setLinkedMob(UUID entity) {
		this.linkedEntities.add(entity);
		setToSave();
	}

	public void cleanLinkedMobs() {
		WrapperBoolean changed = WrapperBoolean.of(false);
		this.linkedEntities.iterate((uuid, iter) -> {
			if (EntityUtils.getEntityByUUID(uuid) != null) {
				iter.remove();
				changed.set(true);
			}
		});
		if (changed.get()) {
			setToSave();
		}
	}

	private final Function<Stream<Branch>, Boolean> PREDICATE_SYNC = s -> s.anyMatch(b -> b.getObjects(this).stream().anyMatch(o -> {
		if (o.getType() instanceof QuestObjectTypeEvent) {
			return ((QuestObjectTypeEvent) o.getType()).hasOneCancelEvent(o); // if an event object, progress sync only if might need to cancel the event
		} else {
			return (!(o.getType() instanceof QuestObjectTypeTimer) || ((QuestObjectTypeTimer) o.getType()).progressionThread().equals(ProgressionThread.SYNC)); // if
																																								// not
																																								// an
																																								// event
																																								// object,
																																								// progress
																																								// sync
																																								// if
																																								// not
																																								// a
																																								// timer
																																								// object
																																								// explicitely
																																								// set
																																								// on
																																								// async
		}
	}));

	public final void updateNextProgressSync() {
		Quest regularQuest = ObjectUtils.castOrNull(this, Quest.class);

		// mark sync/async depending on all branches in the quest
		nextProgressSync.set(false);
		if (branchesStreamResult(PREDICATE_SYNC)) {
			nextProgressSync.set(true);
		} else if (regularQuest != null) {
			for (UUID individual : regularQuest.copyIndividuals()) {
				if (regularQuest.individualBranchesStreamResult(individual, PREDICATE_SYNC)) {
					nextProgressSync.set(true);
					break;
				}
			}
		}
	}

	// ----- abstract quest
	public abstract void fastFail(QuestStopCause stopCause, String error);

	public abstract QuestState getState();

	public abstract boolean isStopping();

	public abstract void setToSave();

	public abstract void setLastUpdate(long lastUpdate);

	public abstract UUID getLeader();

	public abstract Player getParser();

	public final Player getOnlineLeader() {
		return Bukkit.getPlayer(getLeader());
	}

	public final OfflinePlayer getOfflineLeader() {
		return Bukkit.getOfflinePlayer(getLeader());
	}

	// those are abstract so that they can be cached
	public abstract List<UUID> getPlayers(QuestUserRole... roles);

	public abstract List<UUID> getPlayers(Set<QuestUserRole> roles);

	public abstract List<Player> getOnlinePlayers(QuestUserRole... roles);

	public abstract List<Player> getOnlinePlayers(Set<QuestUserRole> roles);

	public final boolean isPlayer(OfflinePlayer player) {
		return isPlayer(player.getUniqueId());
	}

	public abstract boolean isPlayer(UUID player);

	public final boolean isWorldAllowed(World world) {
		return getModel().isWorldAllowed(world, this);
	}

	public abstract String logspamWorldConfig();

	// ----- obj
	@Override
	public final int hashCode() {
		return uuid.hashCode();
	}

	@Override
	public final boolean equals(Object obj) {
		return ObjectUtils.equals(obj, getClass(), q -> q.getUniqueId().equals(uuid));
	}

}
