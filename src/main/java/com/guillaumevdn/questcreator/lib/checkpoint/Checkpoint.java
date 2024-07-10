package com.guillaumevdn.questcreator.lib.checkpoint;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.collection.LowerCaseHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.BranchUtilsFlow;
import com.guillaumevdn.questcreator.lib.checkpoint.element.ElementCheckpoint;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public final class Checkpoint {

	private final String checkpointBranchId, checkpointObjectId;
	private final RWHashMap<UUID, Location> savedLocations;
	private final Location savedSpecificLocation;
	private final RWLowerCaseHashMap<Branch> savedBranches;
	private final RWHashMap<UUID, RWLowerCaseHashMap<Branch>> savedIndividualBranches; // this one might be modified when a player leaves the quest
	private final RWLowerCaseHashMap<String> savedModelVariables;
	private final RWHashMap<UUID, RWLowerCaseHashMap<String>> savedUserVariables; // this one might be modified when a player leaves the quest

	public Checkpoint(String checkpointBranchId, String checkpointObjectId, RWHashMap<UUID, Location> savedLocations, Location savedSpecificLocation,
			RWLowerCaseHashMap<Branch> savedBranches, RWHashMap<UUID, RWLowerCaseHashMap<Branch>> savedIndividualBranches,
			RWLowerCaseHashMap<String> savedModelVariables, RWHashMap<UUID, RWLowerCaseHashMap<String>> savedUserVariables) {
		this.checkpointBranchId = checkpointBranchId;
		this.checkpointObjectId = checkpointObjectId;
		this.savedLocations = savedLocations;
		this.savedSpecificLocation = savedSpecificLocation;
		this.savedBranches = savedBranches;
		this.savedIndividualBranches = savedIndividualBranches;
		this.savedModelVariables = savedModelVariables;
		this.savedUserVariables = savedUserVariables;
	}

	// ----- get
	public String getCheckpointBranchId() {
		return checkpointBranchId;
	}

	public String getCheckpointObjectId() {
		return checkpointObjectId;
	}

	public ElementCheckpoint getElement(AbstractQuest quest) {
		return quest instanceof Quest ? getElement((Quest) quest) : getElement((FunctionalQuest) quest);
	}

	public ElementCheckpoint getElement(Quest quest) {
		return quest.getModelBranchObject(checkpointBranchId, checkpointObjectId).getActualValue().getCheckpoint();
	}

	public ElementCheckpoint getElement(FunctionalQuest quest) {
		return quest.getModelBranchObject(checkpointBranchId, checkpointObjectId).getCheckpoint();
	}

	public RWHashMap<UUID, Location> getSavedLocations() {
		return savedLocations;
	}

	public Location getSavedSpecificLocation() {
		return savedSpecificLocation;
	}

	public RWLowerCaseHashMap<Branch> getSavedBranches() {
		return savedBranches;
	}

	public RWHashMap<UUID, RWLowerCaseHashMap<Branch>> getSavedIndividualBranches() {
		return savedIndividualBranches;
	}

	public RWLowerCaseHashMap<String> getSavedModelVariables() {
		return savedModelVariables;
	}

	public RWHashMap<UUID, RWLowerCaseHashMap<String>> getSavedUserVariables() {
		return savedUserVariables;
	}

	// ----- methods
	public void restore(Quest quest, CheckpointRestoreType restoreType) {
		if (restoreType.equals(CheckpointRestoreType.GLOBAL)) {
			restoreAll(quest);
		} else if (restoreType.equals(CheckpointRestoreType.INDIVIDUAL)) {
			for (UUID user : quest.getPlayers()) {
				restoreIndividual(quest, user);
			}
		}
	}

	public void restoreAll(AbstractQuest quest) {
		WorkerQC.inst().logSpam(quest, null, null, () -> "Restoring all checkpoint " + checkpointBranchId + "/" + checkpointObjectId);

		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		ElementCheckpoint checkpoint = regularQuest != null ? getElement(regularQuest) : getElement((FunctionalQuest) quest);
		boolean notifyBranches = checkpoint != null && checkpoint.getRestoreNotify().parse(quest).orElse(false);
		List<Player> players = quest.getOnlinePlayers();

		// restore objects
		checkpoint.getRestoreObjects().values().forEach(object -> {
			object.getActualValue().attemptToPerformInstantEffects(players, quest, quest.getModel(), quest, null, null, null);
		});

		// location
		QuestCreator.inst().operateSync(() -> {
			players.forEach(player -> {
				Location loc = savedSpecificLocation != null ? savedSpecificLocation : savedLocations.get(player.getUniqueId());
				if (loc != null) {
					player.teleport(savedSpecificLocation);
				}
			});
		});

		// branches
		if (savedBranches != null && !savedBranches.isEmpty()) {
			LowerCaseHashMap<Branch> newBranches = new LowerCaseHashMap<>(savedBranches.size(), 1f);
			quest.replaceBranches(newBranches);
			for (String branchId : savedBranches.keySet()) {
				Branch branch = savedBranches.get(branchId).clone();
				newBranches.put(branchId, branch);
				if (notifyBranches && quest instanceof Quest) {
					BranchUtilsFlow.notifyStart((Quest) quest, branch);
				}
			}
		}

		// individual branches
		if (savedIndividualBranches != null && !savedIndividualBranches.isEmpty() && regularQuest != null) {
			for (UUID user : savedIndividualBranches.keySet()) {
				LowerCaseHashMap<Branch> newBranches = new LowerCaseHashMap<>(savedIndividualBranches.size(), 1f);
				regularQuest.replaceIndividualBranches(user, newBranches);
				for (String branchId : savedBranches.keySet()) {
					Branch branch = savedIndividualBranches.get(user).get(branchId).clone();
					newBranches.put(branchId, branch);
					if (notifyBranches) {
						BranchUtilsFlow.notifyStart(regularQuest, branch);
					}
				}
			}
		}

		// model variables
		if (savedModelVariables != null && !savedModelVariables.isEmpty()) {
			quest.clearModelVariables();
			savedModelVariables.forEach((var, value) -> quest.setModelVariable(var, value));
		}

		// user variables
		if (savedUserVariables != null && !savedUserVariables.isEmpty()) {
			savedUserVariables.forEach((player, vars) -> {
				UserQC user = UserQC.cachedOrNull(player);
				if (user != null) {
					vars.forEach((var, value) -> user.setVariable(var, value));
				}
			});
		}

		// set last update
		quest.setLastUpdate(System.currentTimeMillis());

		// log
		LogUtils.log(LogType.CHECKPOINT_RESTORE_ALL, quest, this);
	}

	public void restoreIndividual(Quest quest, UUID individual) {
		WorkerQC.inst().logSpam(quest, null, Bukkit.getPlayer(individual),
				() -> "Restoring individual checkpoint " + checkpointBranchId + "/" + checkpointObjectId);

		ElementCheckpoint checkpoint = getElement(quest);
		boolean notifyBranches = checkpoint != null && checkpoint.getRestoreNotify().parse(quest).orElse(false);

		// restore objects
		Player player = Bukkit.getPlayer(individual);
		if (player != null) {
			List<Player> plList = CollectionUtils.asList(player);
			checkpoint.getRestoreObjects().values().forEach(object -> {
				object.getActualValue().attemptToPerformInstantEffects(plList, quest, quest.getModel(), quest, null, null, null);
			});
		}

		// location
		Location loc = savedSpecificLocation != null ? savedSpecificLocation : savedLocations.get(individual);
		if (loc != null && player != null) {
			QuestCreator.inst().operateSync(() -> player.teleport(loc), Throwable::printStackTrace);
		}

		// individual branches
		Map<String, Branch> savedUserMap = savedIndividualBranches == null ? null : savedIndividualBranches.get(individual);
		if (savedUserMap != null) {
			for (UUID user : savedIndividualBranches.keySet()) {
				LowerCaseHashMap<Branch> newBranches = new LowerCaseHashMap<>(savedIndividualBranches.size(), 1f);
				quest.replaceIndividualBranches(user, newBranches);
				for (String branchId : savedBranches.keySet()) {
					Branch branch = savedIndividualBranches.get(user).get(branchId).clone();
					newBranches.put(branchId, branch);
					if (notifyBranches) {
						BranchUtilsFlow.notifyStart(quest, branch);
					}
				}
			}
		}

		// user variables
		RWLowerCaseHashMap<String> vars = savedUserVariables != null && !savedUserVariables.isEmpty() ? savedUserVariables.get(individual) : null;
		if (vars != null && !vars.isEmpty()) {
			UserQC user = UserQC.cachedOrNull(player);
			if (user != null) {
				vars.forEach((var, value) -> user.setVariable(var, value));
			}
		}

		// set last update
		quest.setLastUpdate(System.currentTimeMillis());

		// log
		LogUtils.log(LogType.CHECKPOINT_RESTORE_ALL, quest, this, Bukkit.getOfflinePlayer(individual));
	}

}
