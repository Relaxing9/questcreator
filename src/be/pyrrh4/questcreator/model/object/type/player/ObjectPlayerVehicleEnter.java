package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;
import org.bukkit.event.vehicle.VehicleEnterEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.VehicleType;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerVehicleEnter extends AbstractEventQuestObject<VehicleEnterEvent> {

	// base
	public ObjectPlayerVehicleEnter(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_VEHICLE_ENTER, VehicleEnterEvent.class);
		registerSetting(new SettingEnum<VehicleType>("vehicle_type", null, false, VehicleType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICELTYPELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, VehicleEnterEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		VehicleType vehicleType = getSettingEnum("vehicle_type", VehicleType.class).getParsed(quest.getLeader().getPlayer());
		if (loc.isValid(player, player.getLocation()) && (vehicleType == null ? true : vehicleType.equals(VehicleType.get(event.getVehicle())))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
