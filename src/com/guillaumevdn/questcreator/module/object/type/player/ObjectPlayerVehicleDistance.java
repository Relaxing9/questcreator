package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.VehicleType;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectPlayerVehicleDistance extends EventObject<PlayerMoveEvent> {

	// base
	private PPEnum<VehicleType> vehicleType = addComponent(new PPEnum<VehicleType>("vehicle_type", this, null, VehicleType.class, "vehicle type", false, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICELTYPELORE.getLines()));
	private PPDouble distance = addComponent(new PPDouble("distance", this, "1", 0d, Double.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WALKDISTANCELORE.getLines()));

	public ObjectPlayerVehicleDistance(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_VEHICLE_DISTANCE, PlayerMoveEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<VehicleType> getVehicleType() {
		return vehicleType;
	}

	public VehicleType getVehicleType(Player parser) {
		return vehicleType.getParsedValue(parser);
	}

	public PPDouble getDistance() {
		return distance;
	}

	public Double getDistance(Player parser) {
		return distance.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		progress.setGoal(getDistance(quest.getLeader().toPlayer()));
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, PlayerMoveEvent event, Player player) {
		Entity vehicle = player.getVehicle();
		if (vehicle != null) {
			VehicleType vehicleType = getVehicleType(quest.getLeader().toPlayer());
			Player leader = quest.getLeader().toPlayer();
			if ((vehicleType == null ? true : vehicleType.equals(VehicleType.get(vehicle))) && getLocation().isValid(event.getFrom(), player, leader)) {
				double distance = Utils.distance(event.getFrom(), event.getTo());
				if (distance > 0D) {
					// check progress conditions
					ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
					if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
						return BranchProgressAttemptResult.NONE;
					} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
						return BranchProgressAttemptResult.COMPLETE;
					}
					// progress conditions are valid, continue
					progress.alterCurrent(distance);
					return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
				}
			}
		}
		return BranchProgressAttemptResult.NONE;
	}

}
