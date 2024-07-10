package com.guillaumevdn.questcreator.lib.checkpoint.element;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementLocation;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.checkpoint.Checkpoint;
import com.guillaumevdn.questcreator.lib.checkpoint.CheckpointRestoreType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectList;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public class ElementCheckpoint extends ContainerElement {

	private ElementBoolean saveLocation = addBoolean("save_location", Need.optional(false), TextEditorQC.descriptionCheckpointSaveLocation);
	private ElementLocation saveSpecificLocation = addLocation("save_specific_location", Need.optional(),
			TextEditorQC.descriptionCheckpointSaveSpecificLocation);
	private ElementBoolean saveBranches = addBoolean("save_branches", Need.optional(false), SlotPlacement.START_ROW,
			TextEditorQC.descriptionCheckpointSaveBranches);
	private ElementBoolean saveIndividualBranches = hasFunctionalParent() ? null
			: addBoolean("save_individual_branches", Need.optional(false), TextEditorQC.descriptionCheckpointSaveIndividualBranches);
	private ElementBoolean saveModelVariables = addBoolean("save_model_variables", Need.optional(false), TextEditorQC.descriptionCheckpointSaveModelVariables);
	private ElementStringList saveUserVariables = addStringList("save_user_variables", Need.optional(), TextEditorQC.descriptionCheckpointSaveUserVariables);

	private ElementCheckpointRestoreType restoreOnRespawn = add(new ElementCheckpointRestoreType(this, "restore_on_respawn",
			Need.optional(CheckpointRestoreType.NONE), TextEditorQC.descriptionCheckpointRestoreOnRespawn), SlotPlacement.START_ROW);
	private ElementCheckpointRestoreType restoreOnConnect = add(new ElementCheckpointRestoreType(this, "restore_on_connect",
			Need.optional(CheckpointRestoreType.NONE), TextEditorQC.descriptionCheckpointRestoreOnConnect));
	private ElementCheckpointRestoreType restoreOnResume = add(new ElementCheckpointRestoreType(this, "restore_on_resume",
			Need.optional(CheckpointRestoreType.NONE), TextEditorQC.descriptionCheckpointRestoreOnResume));
	private ElementConditions restoreConditions = add(
			new ElementConditions(this, "restore_conditons", Need.optional(), TextEditorQC.descriptionCheckpointRestoreOnConditions));
	private ElementConditions individualRestoreConditions = hasFunctionalParent() ? null
			: add(new ElementConditions(this, "individual_restore_conditons", Need.optional(),
					TextEditorQC.descriptionCheckpointRestoreOnIndividualConditions));
	private ElementBoolean notifyRestore = addBoolean("notify_restore", Need.optional(true), SlotPlacement.START_ROW,
			TextEditorQC.descriptionCheckpointRestoreNotify);
	private ElementQuestObjectList restoreObjects = add(
			new ElementQuestObjectList(true, this, "restore_objects", Need.optional(), TextEditorQC.descriptionCheckpointRestoreObjects));

	public ElementCheckpoint(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	private boolean hasFunctionalParent() {
		Element parent = this;
		while (parent != null) {
			parent = parent.getParent();
			if (ObjectUtils.instanceOf(parent, ElementFunctionalQuestObject.class)) {
				return true;
			}
		}
		return false;
	}

	// ----- get
	public ElementBoolean getSaveLocation() {
		return saveLocation;
	}

	public ElementLocation getSaveSpecificLocation() {
		return saveSpecificLocation;
	}

	public ElementBoolean getSaveBranches() {
		return saveBranches;
	}

	public ElementBoolean getSaveIndividualBranches() {
		return saveIndividualBranches;
	}

	public ElementBoolean getSaveModelVariables() {
		return saveModelVariables;
	}

	public ElementStringList getSaveUserVariables() {
		return saveUserVariables;
	}

	public ElementCheckpointRestoreType getRestoreOnRespawn() {
		return restoreOnRespawn;
	}

	public ElementCheckpointRestoreType getRestoreOnConnect() {
		return restoreOnConnect;
	}

	public ElementCheckpointRestoreType getRestoreOnResume() {
		return restoreOnResume;
	}

	public ElementConditions getRestoreConditions() {
		return restoreConditions;
	}

	public ElementConditions getIndividualRestoreConditions() {
		return individualRestoreConditions;
	}

	public ElementBoolean getRestoreNotify() {
		return notifyRestore;
	}

	public ElementQuestObjectList getRestoreObjects() {
		return restoreObjects;
	}

	public boolean isCheckpointEmpty() {
		if (saveLocation.readContains())
			return false;
		if (saveSpecificLocation.readContains())
			return false;
		if (saveBranches.readContains())
			return false;
		if (saveIndividualBranches != null && saveIndividualBranches.readContains())
			return false;
		if (saveModelVariables.readContains())
			return false;
		if (saveUserVariables.readContains())
			return false;
		if (restoreOnRespawn.readContains())
			return false;
		if (restoreOnConnect.readContains())
			return false;
		if (restoreOnResume.readContains())
			return false;
		if (!restoreConditions.getConditions().isEmpty())
			return false;
		if (individualRestoreConditions != null && !individualRestoreConditions.getConditions().isEmpty())
			return false;
		return true;
	}

	// ----- methods
	public Checkpoint save(AbstractQuest quest, Branch fromBranch) {
		if (isCheckpointEmpty()) {
			return null;
		}
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		RWHashMap<UUID, Location> savedLocations = new RWHashMap<>(10, 1f);
		Location savedSpecificLocation = saveSpecificLocation.parse(quest).orNull();
		RWLowerCaseHashMap<Branch> savedBranches = new RWLowerCaseHashMap<>(5, 1f);
		if (savedSpecificLocation == null && saveLocation.parse(quest).orElse(false)) {
			for (UUID uuid : quest.getPlayers()) {
				OfflinePlayer player = Bukkit.getPlayer(uuid);
				Location loc = player == null || !player.isOnline() ? null : player.getPlayer().getLocation();
				savedLocations.put(uuid, loc == null ? quest.getReplacerData().getLocationOrPlayer() : loc);
			}
		}
		if (saveBranches.parse(quest).orElse(false) && quest.countBranches() != 0) {
			quest.iterateBranches((branchId, branch) -> savedBranches.put(branchId, branch));
		}
		RWHashMap<UUID, RWLowerCaseHashMap<Branch>> savedIndividualBranches = new RWHashMap<>(10, 1f);
		if (regularQuest != null && saveIndividualBranches.parse(quest).orElse(false) && regularQuest.countIndividualBranches() != 0) {
			regularQuest.copyIndividuals().forEach(individual -> {
				List<Branch> branches = regularQuest.shallowCopyIndividualBranches(individual);
				if (branches != null) {
					RWLowerCaseHashMap<Branch> mapClone = new RWLowerCaseHashMap<>(5, 1f);
					for (Branch branch : branches) {
						mapClone.put(branch.getBranchId(), branch);
					}
					savedIndividualBranches.put(individual, mapClone);
				}
			});
		}
		RWLowerCaseHashMap<String> modelVariables = new RWLowerCaseHashMap<>(5, 1f);
		if (saveModelVariables.parse(quest).orElse(false)) {
			quest.iterateModelVariables((variable, value) -> modelVariables.put(variable, value));
		}
		RWHashMap<UUID, RWLowerCaseHashMap<String>> userVariables = new RWHashMap<>(10, 1f);
		List<String> saveUserVariables = this.saveUserVariables.parse(quest).orEmptyList();
		quest.getPlayers().forEach(player -> {
			UserQC user = UserQC.cachedOrNull(player);
			if (user != null) {
				RWLowerCaseHashMap<String> vars = new RWLowerCaseHashMap<>(5, 1f);
				saveUserVariables.forEach(var -> {
					if (user.hasVariable(var)) {
						vars.put(var, user.getVariable(var));
					}
				});
				if (!vars.isEmpty()) {
					userVariables.put(player, vars);
				}
			}
		});
		return new Checkpoint(fromBranch.getBranchId(), fromBranch.getObjectId(), savedLocations, savedSpecificLocation, savedBranches, savedIndividualBranches,
				modelVariables, userVariables);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.REPEATER;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> saving = new ArrayList<>();
		saveLocation.parseGeneric().ifPresentDo(saveLocation -> {
			if (saveLocation) {
				saving.add("location");
			}
		});
		saveSpecificLocation.parseGeneric().ifPresentDo(saveSpecificLocation -> {
			if (saveSpecificLocation != null) {
				saving.add("specific location");
			}
		});
		saveBranches.parseGeneric().ifPresentDo(saveBranches -> {
			if (saveBranches) {
				saving.add("branches");
			}
		});
		if (saveIndividualBranches != null) {
			saveIndividualBranches.parseGeneric().ifPresentDo(saveIndividualBranches -> {
				if (saveIndividualBranches) {
					saving.add("individual branches");
				}
			});
		}
		saveModelVariables.parseGeneric().ifPresentDo(saveModelVariables -> {
			if (saveModelVariables) {
				saving.add("model variables");
			}
		});
		saveUserVariables.parseGeneric().ifPresentDo(saveUserVariables -> {
			if (saveUserVariables != null) {
				saving.add("user variables");
			}
		});
		List<String> restore = new ArrayList<>();
		restoreOnRespawn.parseGeneric().ifPresentDo(restoreOnRespawn -> {
			if (restoreOnRespawn != null) {
				saving.add("on respawn (" + restoreOnRespawn + ")");
			}
		});
		restoreOnConnect.parseGeneric().ifPresentDo(restoreOnConnect -> {
			if (restoreOnConnect != null) {
				saving.add("on connect (" + restoreOnConnect + ")");
			}
		});
		restoreOnResume.parseGeneric().ifPresentDo(restoreOnResume -> {
			if (restoreOnResume != null) {
				saving.add("on resume (" + restoreOnResume + ")");
			}
		});
		if (restoreConditions.getConditions().size() != 0) {
			saving.add(StringUtils.pluralizeAmountDesc("restore condition", restoreConditions.getConditions().size()));
		}
		if (individualRestoreConditions.getConditions().size() != 0) {
			saving.add(StringUtils.pluralizeAmountDesc("individual restore condition", individualRestoreConditions.getConditions().size()));
		}
		if (saving.isEmpty() || restore.isEmpty()) {
			return null;
		}
		List<String> value = new ArrayList<>();
		value.add("save " + StringUtils.toTextString(", ", saving));
		value.add("restore " + StringUtils.toTextString(", ", restore));
		return value;
	}

}
