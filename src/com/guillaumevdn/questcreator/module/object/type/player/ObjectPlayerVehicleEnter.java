package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.vehicle.VehicleEnterEvent;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.VehicleType;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class ObjectPlayerVehicleEnter extends EventObject<VehicleEnterEvent> {

	// base
	private PPEnum<VehicleType> vehicleType = addComponent(new PPEnum<VehicleType>("vehicle_type", this, null, VehicleType.class, "vehicle type", false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICELTYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerVehicleEnter(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_VEHICLE_ENTER, VehicleEnterEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<VehicleType> getVehicleType() {
		return vehicleType;
	}

	public VehicleType getVehicleType(Player parser) {
		return vehicleType.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, VehicleEnterEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		VehicleType vehicleType = getVehicleType(leader);
		if (getLocation().isValid(player, leader)
				&& (vehicleType == null ? true : vehicleType.equals(VehicleType.get(event.getVehicle())))
				&& checkAndTakeProgressConditions(quest)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
