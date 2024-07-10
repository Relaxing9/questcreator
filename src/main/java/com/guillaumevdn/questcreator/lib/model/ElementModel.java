package com.guillaumevdn.questcreator.lib.model;

import java.io.File;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementPermission;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementText;
import com.guillaumevdn.gcore.lib.element.type.container.ElementCommandRestriction;
import com.guillaumevdn.gcore.lib.element.type.container.ElementDynmapMarker;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.element.type.container.ElementWorldRestriction;
import com.guillaumevdn.gcore.lib.element.type.map.ElementStringMap;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivatorReferenceList;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranchList;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.element.container.ElementDialogReset;
import com.guillaumevdn.questcreator.lib.element.container.ElementQuestCooldown;
import com.guillaumevdn.questcreator.lib.element.map.ElementQuestStatusItemMap;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestEndTypeObjectListCollection;
import com.guillaumevdn.questcreator.lib.time.ElementTimeLimitGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementModel extends AbstractElementModel {

	private ElementString displayName = addString("display_name", Need.optional(getId()), TextEditorQC.descriptionModelDisplayName);
	private ElementText description = addText("description", Need.optional(), TextEditorQC.descriptionModelDescription);
	private ElementText descriptionPlaceholder = addText("description_placeholder", Need.optional(), TextEditorQC.descriptionModelDescriptionPlaceholder);
	private ElementText informationMessage = addText("information_message", Need.optional(), TextEditorQC.descriptionModelDescription);
	private ElementNotify startNotify = addNotify("start_notify", Need.optional(), TextEditorQC.descriptionModelStartNotify);
	private ElementNotify progressNotify = addNotify("progress_notify", Need.optional(), TextEditorQC.descriptionModelProgressNotify);
	private ElementBoolean progressNotifyScoreboard = addBoolean("progress_notify_scoreboard", Need.optional(true),
			TextEditorQC.descriptionModelProgressNotifyScoreboard);
	private ElementInteger displayPriority = addInteger("display_priority", Need.optional(), 0, TextEditorQC.descriptionModelDisplayPriority);

	private ElementItem allStatusItem = addItem("all_status_item", Need.optional(), ElementItemMode.BUILDABLE, SlotPlacement.START_ROW,
			TextEditorQC.descriptionModelAllStatusItem);
	private ElementQuestStatusItemMap statusItems = add(
			new ElementQuestStatusItemMap(this, "status_items", Need.optional(), TextEditorQC.descriptionModelStatusItems));
	private ElementDynmapMarker dynmapMarker = !QuestCreator.inst().getIntegration("dynmap").isActivated() ? null
			: addDynmapMarker("dynmap_marker", Need.optional(), TextEditorQC.descriptionModelDynmapMarker);

	private ElementPermission permissionStartRestriction = addPermission("permission_start_restriction", Need.optional(), SlotPlacement.SKIP_ONE,
			TextEditorQC.descriptionModelPermissionStartRestriction);
	private ElementPermission permissionStartCommandRestriction = addPermission("permission_start_command_restriction", Need.optional(),
			TextEditorQC.descriptionModelPermissionStartCommandRestriction);
	private ElementConditions conditionsStartRestriction = add(
			new ElementConditions(this, "conditions_start_restriction", Need.optional(), TextEditorQC.descriptionModelConditionsStartRestriction));
	private ElementWorldRestriction worldRestriction = addWorldRestriction("world_restriction", Need.optional(), TextEditorQC.descriptionModelWorldRestriction);
	private ElementCommandRestriction commandRestriction = addCommandRestriction("command_restriction", Need.optional(),
			TextEditorQC.descriptionModelCommandRestriction);

	private ElementModelSaving saving = add(new ElementModelSaving(this, "saving", Need.optional(ModelSaving.ENABLED), TextEditorQC.descriptionModelSaving),
			SlotPlacement.START_ROW);
	private ElementQuestCompletion completion = add(new ElementQuestCompletion(this, "completion", Need.optional(), TextEditorQC.descriptionModelCompletion));
	private ElementTimeLimitGoto timeLimit = add(new ElementTimeLimitGoto(this, "time_limit", Need.optional(), TextEditorQC.descriptionModelTimeLimit));
	private ElementQuestCooldown cooldown = add(new ElementQuestCooldown(this, "cooldown", Need.optional(), TextEditorQC.descriptionModelCooldown));
	private ElementInteger maxConcurrentInstances = addInteger("max_concurrent_instances", Need.optional(0), -1,
			TextEditorQC.descriptionModelMaxConcurrentInstances);
	private ElementBoolean maxConcurrentInstancesQueue = addBoolean("max_concurrent_instances_queue", Need.optional(false),
			TextEditorQC.descriptionModelMaxConcurrentInstancesQueue);
	private ElementStringMap modelVariables = addStringMap("model_variables", Need.optional(), TextEditorQC.descriptionModelModelVariables);

	private ElementInteger minPlayers = addInteger("min_players", Need.optional(1), 1, SlotPlacement.START_ROW, TextEditorQC.descriptionModelMinPlayers);
	private ElementInteger maxPlayers = addInteger("max_players", Need.optional(1), 1, TextEditorQC.descriptionModelMaxPlayers);
	private ElementInteger minActivePlayers = addInteger("min_active_players", Need.optional(1), 1, TextEditorQC.descriptionModelMinActivePlayers);
	private ElementBoolean allowLeaderStop = addBoolean("allow_leader_stop", Need.optional(true), TextEditorQC.descriptionModelAllowLeaderStop);
	private ElementBoolean disposeOnLeaderDisconnect = addBoolean("dispose_on_leader_disconnect", Need.optional(true),
			TextEditorQC.descriptionModelDisposeOnLeaderDisconnect);
	private ElementBoolean onlyLeaderParsing = addBoolean("only_leader_parsing", Need.optional(false), TextEditorQC.descriptionModelOnlyLeaderParsing);
	private ElementNotify notifyCoopPlayerLeave = addNotify("notify_coop_player_leave", Need.optional(), TextEditorQC.descriptionModelNotifyCoopPlayerLeave);
	private ElementBoolean bypassMaxConcurrentQuestsPerPlayer = addBoolean("bypass_max_concurrent_quests_per_player", Need.optional(false),
			TextEditorQC.descriptionModelBypassMaxConcurrentQuestsPerPlayer);

	private ElementBranchList branches = add(new ElementBranchList(this, "branches", Need.required(), TextEditorQC.descriptionModelBranches),
			SlotPlacement.START_ROW);
	private ElementQuestEndTypeObjectListCollection endObjects = add(
			new ElementQuestEndTypeObjectListCollection(this, "end_objects", Need.optional(), TextEditorQC.descriptionModelEndObjects));
	private ElementBoolean endObjectsForOfflinePlayers = addBoolean("end_objects_for_offline_players", Need.optional(true),
			TextEditorQC.descriptionModelEndObjectsForOfflinePlayers);
	private ElementActivatorReferenceList activators = add(
			new ElementActivatorReferenceList(this, "activators", Need.optional(), TextEditorQC.descriptionModelActivators), SlotPlacement.SKIP_ONE);
	private ElementStringList activatorsDialog = addStringList("activators_dialog", Need.optional(), TextEditorQC.descriptionModelActivatorsDialog);
	private ElementDouble activatorsDialogAutoStartDistance = addDouble("activators_dialog_auto_start_distance", Need.optional(5d), -1d,
			TextEditorQC.descriptionDialogAutoStartDistance);
	private ElementDialogReset activatorsDialogResetDialog = add(
			new ElementDialogReset(this, "activators_dialog_reset", Need.optional(), false, TextEditorQC.descriptionModelActivatorsDialogReset));

	public ElementModel(File file, String id) {
		super(file, id);
	}

	// ----- get
	public ElementString getDisplayName() {
		return displayName;
	}

	public ElementText getDescription() {
		return description;
	}

	public ElementText getDescriptionPlaceholder() {
		return descriptionPlaceholder;
	}

	public ElementText getInformationMessage() {
		return informationMessage;
	}

	public ElementNotify getStartNotify() {
		return startNotify;
	}

	public ElementNotify getProgressNotify() {
		return progressNotify;
	}

	public ElementBoolean getProgressNotifyScoreboard() {
		return progressNotifyScoreboard;
	}

	public ElementInteger getDisplayPriority() {
		return displayPriority;
	}

	public ElementDynmapMarker getDynmapMarker() {
		return dynmapMarker;
	}

	public ElementItem getAllStatusItem() {
		return allStatusItem;
	}

	public ElementQuestStatusItemMap getStatusItems() {
		return statusItems;
	}

	public ElementPermission getPermissionStartRestriction() {
		return permissionStartRestriction;
	}

	public ElementPermission getPermissionStartCommandRestriction() {
		return permissionStartCommandRestriction;
	}

	public ElementConditions getConditionsStartRestriction() {
		return conditionsStartRestriction;
	}

	@Override
	public ElementWorldRestriction getWorldRestriction() {
		return worldRestriction;
	}

	public ElementCommandRestriction getCommandRestriction() {
		return commandRestriction;
	}

	public ElementQuestCooldown getCooldown() {
		return cooldown;
	}

	public ElementTimeLimitGoto getTimeLimit() {
		return timeLimit;
	}

	public ElementModelSaving getSaving() {
		return saving;
	}

	public ElementQuestCompletion getCompletion() {
		return completion;
	}

	@Override
	public ElementInteger getMaxCompletions() {
		return completion.getMaxCompletions();
	}

	public ElementInteger getMaxConcurrentInstances() {
		return maxConcurrentInstances;
	}

	public ElementBoolean getMaxConcurrentInstancesQueue() {
		return maxConcurrentInstancesQueue;
	}

	@Override
	public ElementStringMap getModelVariables() {
		return modelVariables;
	}

	public ElementInteger getMinPlayers() {
		return minPlayers;
	}

	public ElementInteger getMaxPlayers() {
		return maxPlayers;
	}

	public ElementInteger getMinActivePlayers() {
		return minActivePlayers;
	}

	public ElementBoolean getAllowLeaderStop() {
		return allowLeaderStop;
	}

	public ElementBoolean getDisposeOnLeaderDisconnect() {
		return disposeOnLeaderDisconnect;
	}

	public ElementBoolean getOnlyLeaderParsing() {
		return onlyLeaderParsing;
	}

	public ElementNotify getNotifyCoopPlayerLeave() {
		return notifyCoopPlayerLeave;
	}

	public ElementBoolean getBypassMaxConcurrentQuestsPerPlayer() {
		return bypassMaxConcurrentQuestsPerPlayer;
	}

	public ElementActivatorReferenceList getActivators() {
		return activators;
	}

	public ElementStringList getActivatorsDialog() {
		return activatorsDialog;
	}

	public ElementDouble getActivatorsDialogAutoStartDistance() {
		return activatorsDialogAutoStartDistance;
	}

	public ElementDialogReset getActivatorsDialogResetDialog() {
		return activatorsDialogResetDialog;
	}

	public ElementBranchList getBranches() {
		return branches;
	}

	public ElementQuestEndTypeObjectListCollection getEndObjects() {
		return endObjects;
	}

	public ElementBoolean getEndObjectsForOfflinePlayers() {
		return endObjectsForOfflinePlayers;
	}

	// ----- methods
	@Override
	public Mat editorIconType() {
		for (ElementItem item : statusItems.values()) {
			Mat type = item.getType().parseGeneric().orNull();
			if (type != null) {
				return type;
			}
		}
		return CommonMats.DIAMOND_SWORD;
	}

}
