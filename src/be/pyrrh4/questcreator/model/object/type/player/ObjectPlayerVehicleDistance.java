package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPDouble;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.util.VehicleType;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerVehicleDistance extends EventObject<PlayerMoveEvent> {

	// base
	private PPEnum<VehicleType> vehicleType = addComponent(new PPEnum<VehicleType>("vehicle_type", this, null, VehicleType.class, "vehicle type", false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VEHICELTYPELORE.getLines()));
	private PPDouble distance = addComponent(new PPDouble("distance", this, "1", 0d, Double.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WALKDISTANCELORE.getLines()));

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
		progress.setGoal(getDistance(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerMoveEvent event, Player player) {
		Entity vehicle = player.getVehicle();
		if (vehicle != null) {
			VehicleType vehicleType = getVehicleType(quest.getLeader().getPlayer());
			Player leader = quest.getLeader().getPlayer();
			if ((vehicleType == null ? true : vehicleType.equals(VehicleType.get(vehicle))) && getLocation().isValid(event.getFrom(), player, leader)) {
				double distance = Utils.distance(event.getFrom(), event.getTo());
				if (distance > 0D) {
					progress.alterCurrent(distance);
					return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
				}
			}
		}
		return CallResult.NONE;
	}

}
