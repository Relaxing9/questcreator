package be.pyrrh4.questcreator.loadable.setting.complex;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.loadable.QCLoadable;

public class PlayerRelativeLocation extends QCLoadable<PlayerRelativeLocation> implements Cloneable {

	// base
	public PlayerRelativeLocation(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
		registerSetting(new SettingDouble("horizontal_angle", "0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_HORIZONTALANGLELORE.getLines()));
		registerSetting(new SettingDouble("vertical_offset", "0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_VERTICALOFFSETLORE.getLines()));
		registerSetting(new SettingDouble("distance", "0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_DISTANCELORE.getLines()));
		registerSetting(new SettingBoolean("random_player", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_RANDOMPLAYERLORE.getLines()));
	}

	// copy
	/** Copy settings to the specified object */
	public void copySettings(PlayerRelativeLocation other) {
		other.getSettingDouble("horizontal_angle").setValue(getSettingDouble("horizontal_angle").getValue());
		other.getSettingDouble("vertical_offset").setValue(getSettingDouble("vertical_offset").getValue());
		other.getSettingDouble("distance").setValue(getSettingDouble("distance").getValue());
		other.getSettingBoolean("random_player").setValue(getSettingBoolean("random_player").getValue());
	}

	// get
	public Double getHorizontalAngle(Player parsing) {
		return getSettingDouble("horizontal_angle").getParsed(parsing);
	}

	public Double getVerticalOffset(Player parsing) {
		return getSettingDouble("vertical_offset").getParsed(parsing);
	}

	public Double getDistance(Player parsing) {
		return getSettingDouble("distance").getParsed(parsing);
	}

	public Boolean getRandomPlayer(Player parsing) {
		return getSettingBoolean("random_player").getParsed(parsing);
	}

	// methods
	public boolean isEmpty() {
		String horizontalAngle = getSettingDouble("horizontal_angle").getValue();
		String verticalOffset = getSettingDouble("vertical_offset").getValue();
		String distance = getSettingDouble("distance").getValue();
		String randomPlayer = getSettingBoolean("random_player").getValue();
		return (horizontalAngle == null || horizontalAngle.equals("0"))
				&& (verticalOffset == null || verticalOffset.equals("0"))
				&& (distance == null || distance.equals("0"))
				&& (randomPlayer == null || randomPlayer.equals("faslse"));
	}

	public Location getFor(Player player) {
		Double horizontalAngle = getSettingDouble("horizontal_angle").getParsed(player);
		Double verticalOffset = getSettingDouble("vertical_offset").getParsed(player);
		Double distance = getSettingDouble("distance").getParsed(player);
		if (horizontalAngle == null || verticalOffset == null || distance == null) return null;
		Location base = player.getLocation();
		double sign = Math.signum(distance);
		double dist = Math.abs(distance);
		double horizontalRad = Math.toRadians(-horizontalAngle - base.getYaw());
		double x = base.getX() + sign * (dist * Math.sin(horizontalRad));
		double y = base.getY() + verticalOffset;
		double z = base.getZ() + sign * (dist * Math.cos(horizontalRad));
		return new Location(base.getWorld(), x, y, z);
	}

	// overriden
	@Override
	public PlayerRelativeLocation clone() {
		PlayerRelativeLocation clone = new PlayerRelativeLocation(loadParent(), getId(), loadMandatory(), loadIcon(), Utils.asList(loadDescription()));
		clone.getSettingDouble("horizontal_angle").setValue(getSettingDouble("horizontal_angle").getValue());
		clone.getSettingDouble("vertical_offset").setValue(getSettingDouble("vertical_offset").getValue());
		clone.getSettingDouble("distance").setValue(getSettingDouble("distance").getValue());
		clone.getSettingBoolean("random_player").setValue(getSettingBoolean("random_player").getValue());
		return clone;
	}

}
