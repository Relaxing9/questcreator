package com.guillaumevdn.questcreator.integration.worldedit;

import java.io.File;

import org.bukkit.Location;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.gcore.lib.util.ServerVersion;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

public abstract class WorldEditIntegration extends PluginIntegration {

	// base
	public QObjectType OBJECT_SERVER_WORLDEDIT_SCHEMATIC_PASTE = null;

	public WorldEditIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// object types
		this.OBJECT_SERVER_WORLDEDIT_SCHEMATIC_PASTE = QObjectType.registerType("SERVER_WORLDEDIT_SCHEMATIC_PASTE", ObjectServerWorldEditSchematicPaste.class, Category.SERVER, CPLocation.Need.REQUIRED, ServerVersion.UNSUPPORTED, ServerVersion.MC_1_12, "WorldEdit");
		// register
		QuestCreator.inst().setIntegrationWorldEdit(this);
	}

	@Override
	public void disable() {
		// object types
		this.OBJECT_SERVER_WORLDEDIT_SCHEMATIC_PASTE = OBJECT_SERVER_WORLDEDIT_SCHEMATIC_PASTE.unregister();
		// unregister
		QuestCreator.inst().setIntegrationWorldEdit(null);
	}

	// abstract
	public abstract void pasteSchematic(Location location, File schematicFile) throws Throwable;

}
