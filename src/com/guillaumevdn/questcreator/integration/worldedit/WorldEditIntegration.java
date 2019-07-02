package com.guillaumevdn.questcreator.integration.worldedit;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.gcore.lib.util.ServerVersion;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

public class WorldEditIntegration extends PluginIntegration {

	// base
	private WorldEditUtils utils;
	public QObjectType OBJECT_SERVER_WORLDEDIT_SCHEMATIC_PASTE = null;

	public WorldEditIntegration(String pluginName) throws Throwable {
		super(pluginName);
		this.utils = ServerVersion.CURRENT.isAtLeast(ServerVersion.MC_1_13) ?
				new WorldEditUtils113()
				: new WorldEditUtilsLegacy();
	}

	// get
	public WorldEditUtils getUtils() {
		return utils;
	}

	// methods
	@Override
	public void enable() {
		// object types
		this.OBJECT_SERVER_WORLDEDIT_SCHEMATIC_PASTE = QObjectType.registerType("SERVER_WORLDEDIT_SCHEMATIC_PASTE", ObjectServerWorldEditSchematicPaste.class, Category.SERVER, CPLocation.Need.REQUIRED, ServerVersion.UNSUPPORTED, ServerVersion.HIGHEST, "WorldEdit");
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

}
