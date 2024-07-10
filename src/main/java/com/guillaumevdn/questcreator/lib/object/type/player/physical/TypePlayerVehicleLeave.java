package com.guillaumevdn.questcreator.lib.object.type.player.physical;

import org.bukkit.entity.Player;
import org.bukkit.event.vehicle.VehicleExitEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.entity.VehicleType;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerVehicleLeave extends QuestObjectTypeEventGoalCustom<VehicleExitEvent> {

	public TypePlayerVehicleLeave(String id) {
		super(id, CommonMats.RAIL, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().VEHICLE_EXIT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addVehicleType("vehicle_type", Need.optional(), TextEditorQC.descriptionObjectTypePlayerVehicleLeaveVehicleType);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, VehicleExitEvent event,
			Player eventPlayer) {
		VehicleType vehicleType = object.directParseOrNull("vehicle_type", call);
		if (vehicleType != null && !vehicleType.equals(VehicleType.fromEntity(event.getVehicle()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected vehicle type " + vehicleType + " but found " + VehicleType.fromEntity(event.getVehicle()));
			return false;
		}
		return true;
	}

}
