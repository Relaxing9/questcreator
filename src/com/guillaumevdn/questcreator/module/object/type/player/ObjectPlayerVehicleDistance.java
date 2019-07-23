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
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class ObjectPlayerVehicleDistance extends EventObject<PlayerMoveEvent> {

	// base
	private PPEnum<VehicleType> vehicleType = addComponent(new PPEnum<VehicleType>("vehicle_type", this, null, VehicleType.class, "vehicle type", false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICELTYPELORE.getLines()));
	private PPDouble distance = addComponent(new PPDouble("distance", this, "1", 0d, Double.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WALKDISTANCELORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getDistance(quest.getLeader().toPlayer()));
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerMoveEvent event, Player player) {
		Entity vehicle = player.getVehicle();
		if (vehicle != null) {
			VehicleType vehicleType = getVehicleType(quest.getLeader().toPlayer());
			Player leader = quest.getLeader().toPlayer();
			if ((vehicleType == null ? true : vehicleType.equals(VehicleType.get(vehicle))) && getLocation().isValid(event.getFrom(), player, leader)) {
				double distance = Utils.distance(event.getFrom(), event.getTo());
				if (distance > 0D
						&& checkAndTakeProgressConditions(quest)) {
					progress.alterCurrent(distance);
					return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
				}
			}
		}
		return CallResult.NONE;
	}

}
