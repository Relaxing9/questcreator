package com.guillaumevdn.questcreator.lib.object.type.player.move;

import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.entity.VehicleType;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.ObjectTypeDistance;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerVehicleDistance extends QuestObjectTypeTimerGoalCustom implements ObjectTypeDistance {

	public TypePlayerVehicleDistance(String id) {
		super(id, CommonMats.RAIL, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				AllowWaitAfterMatchFail.YES, ProgressionThread.ASYNC, ConfigQC.questTimerAsyncTaskTicks);
	}

	// ----- elements
	@Override
	protected double minValueGenericGoal() {
		return 0.01d;
	}

	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addVehicleType("vehicle_type", Need.optional(), TextEditorQC.descriptionObjectTypePlayerVehicleDistanceVehicleType);
	}

	@Override
	public double getRemainingDistance(Quest quest, Branch branch, ElementQuestObject object, RWDoublePair progression, List<UUID> players,
			List<Player> playersOnline) {
		return progression.getB() - progression.getA();
	}

	// ----- call
	public RWWeakHashMap<ObjectProgression, WeakHashMap<Player, Location>> lastLocations = new RWWeakHashMap<>(2, 1f);

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		Position position = object.directParseOrNull("position", call);
		VehicleType vehicleType = object.directParseOrNull("vehicle_type", call);
		WeakHashMap<Player, Location> locs = lastLocations.computeIfAbsent(progression, __ -> new WeakHashMap<>());

		playersOnline.forEach(player -> {
			if (isInVehicle(player, vehicleType) && (position == null || position.match(player))) {
				Location last = locs.get(player);
				Location curr = player.getVehicle().getLocation();
				if (last != null && last.getWorld().equals(player.getWorld())) {
					progression.alterDefault(last.distance(curr));
				}
				locs.put(player, curr);
			} else {
				locs.remove(player);
			}
		});
	}

	// ----- call
	protected boolean isInVehicle(Player player, VehicleType vehicleType) {
		if (player.isFlying() || (Version.ATLEAST_1_9 && player.isGliding())) {
			return false;
		}
		Entity vehicle = player.getVehicle();
		if (vehicle == null) {
			return false;
		}
		if (vehicleType != null && !vehicleType.equals(VehicleType.fromEntity(vehicle))) {
			return false;
		}
		return true;
	}

}
