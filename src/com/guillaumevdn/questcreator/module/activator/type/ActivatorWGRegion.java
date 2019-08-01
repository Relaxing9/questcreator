package com.guillaumevdn.questcreator.module.activator.type;

import java.util.List;

import org.bukkit.World;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPWorld;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ActivatorType;

public class ActivatorWGRegion extends Activator {

	// base
	private PPWorld world = addComponent(new PPWorld("world", this, null, true, 1, EditorGUI.ICON_WORLD, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_WORLDLORE.getLines()));
	private PPString region = addComponent(new PPString("region", this, null, true, 2, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_REGIONLORE.getLines()));

	public ActivatorWGRegion(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.WORLDGUARD_REGION, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
