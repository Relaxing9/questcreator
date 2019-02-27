package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.util.VehicleType;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerVehicleDistance extends AbstractEventQuestObject<PlayerMoveEvent> {

	// base
	public ObjectPlayerVehicleDistance(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_VEHICLE_DISTANCE, PlayerMoveEvent.class);
		registerSetting(new SettingEnum<VehicleType>("vehicle_type", null, false, VehicleType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICELTYPELORE.getLines()));
		registerSetting(new SettingDouble("distance", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICLEDISTANCELORE.getLines()));
	}

	// get
	public VehicleType getVehicleType(Player parsing) {
		return getSettingEnum("vehicle_type", VehicleType.class).getParsed(parsing);
	}

	public Double getDistance(Player parsing) {
		return getSettingDouble("distance").getParsed(parsing);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getDistance(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerMoveEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		VehicleType vehicleType = getVehicleType(quest.getLeader().getPlayer());
		Entity vehicle = player.getVehicle();
		if (vehicle != null && (vehicleType == null ? true : vehicleType.equals(VehicleType.get(vehicle))) && loc.isValid(player, event.getFrom())) {
			double distance = Utils.distance(event.getFrom(), event.getTo());
			if (distance > 0D) {
				progress.alterCurrent(distance);
				return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
			}
		}
		return CallResult.NONE;
	}

}
