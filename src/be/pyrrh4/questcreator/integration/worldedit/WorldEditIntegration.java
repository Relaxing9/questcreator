package be.pyrrh4.questcreator.integration.worldedit;

import java.io.File;

import org.bukkit.Location;

import com.sk89q.worldedit.CuboidClipboard;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldVector;
import com.sk89q.worldedit.bukkit.BukkitWorld;

import be.pyrrh4.pyrcore.lib.integration.PluginIntegration;
import be.pyrrh4.pyrcore.lib.util.ServerVersion;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.QObjectType.Category;
import be.pyrrh4.questcreator.util.parseable.container.CPLocation;


public class WorldEditIntegration extends PluginIntegration {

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

	public void pasteSchematic(Location location, File schematicFile) throws Throwable {
		BukkitWorld world = new BukkitWorld(location.getWorld());
		EditSession es = new EditSession(world, 999999999);
		CuboidClipboard cc = CuboidClipboard.loadSchematic(schematicFile);
		cc.paste(es, new WorldVector(world, location.getX(), location.getY(), location.getZ()), false);
	}

}
