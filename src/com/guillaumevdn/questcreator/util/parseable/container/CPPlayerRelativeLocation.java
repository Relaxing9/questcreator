package com.guillaumevdn.questcreator.util.parseable.container;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.questcreator.QCEditorLocale;

public class CPPlayerRelativeLocation extends ContainerParseable {

	// base
	private PPDouble horizontalAngle = addComponent(new PPDouble("horizontal_angle", this, "0", 0d, 360d, false, 0, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_HORIZONTALANGLELORE.getLines()));
	private PPDouble verticalOffset = addComponent(new PPDouble("vertical_offset", this, "0", Double.MIN_VALUE, Double.MAX_VALUE, false, 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_VERTICALOFFSETLORE.getLines()));
	private PPDouble distance = addComponent(new PPDouble("distance", this, "0", 0d, Double.MAX_VALUE, false, 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_DISTANCELORE.getLines()));
	private PPBoolean randomPlayer = addComponent(new PPBoolean("random_player", this, "false", false, 3, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_PLAYERRELATIVELOCATION_RANDOMPLAYERLORE.getLines()));

	public CPPlayerRelativeLocation(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "location setting", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPDouble getHorizontalAngle() {
		return horizontalAngle;
	}

	public Double getHorizontalAngle(Player parser) {
		return horizontalAngle.getParsedValue(parser);
	}

	public PPDouble getVerticalOffset() {
		return verticalOffset;
	}

	public Double getVerticalOffset(Player parser) {
		return verticalOffset.getParsedValue(parser);
	}

	public PPDouble getDistance() {
		return distance;
	}

	public Double getDistance(Player parser) {
		return distance.getParsedValue(parser);
	}

	public PPBoolean getRandomPlayer() {
		return randomPlayer;
	}

	public Boolean getRandomPlayer(Player parser) {
		return randomPlayer.getParsedValue(parser);
	}
	
	// methods
	public Location getParsedValue(Player player, Player parser) {
		Double horizontalAngle = getHorizontalAngle(parser);
		Double verticalOffset = getVerticalOffset(parser);
		Double distance = getDistance(parser);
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

	// clone
	protected CPPlayerRelativeLocation() {
		super();
	}

	@Override
	public CPPlayerRelativeLocation clone() {
		return (CPPlayerRelativeLocation) super.clone();
	}

}
