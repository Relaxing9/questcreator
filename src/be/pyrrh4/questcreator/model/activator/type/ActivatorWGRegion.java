package be.pyrrh4.questcreator.model.activator.type;

import java.util.List;

import org.bukkit.World;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPWorld;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.activator.Activator;
import be.pyrrh4.questcreator.model.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;

public class ActivatorWGRegion extends Activator {

	// base
	private PPWorld world = addComponent(new PPWorld("world", this, null, true, 1, EditorGUI.ICON_WORLD, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_WORLDLORE.getLines()));
	private PPString region = addComponent(new PPString("region", this, null, true, 2, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_REGIONLORE.getLines()));

	public ActivatorWGRegion(String id, Parseable parent, String typeName, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.WORLDGUARD_REGION, Utils.asList(StartCause.AUTO_START, StartCause.COMMAND, StartCause.COMMAND_ADMIN, StartCause.PLUGIN), parent, typeName, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPWorld getWorld() {
		return world;
	}

	public World getWorld(Player parser) {
		return world.getParsedValue(parser);
	}

	public PPString getRegion() {
		return region;
	}

	public String getRegion(Player parser) {
		return region.getParsedValue(parser);
	}

}
