package com.guillaumevdn.questcreator.integration.worldedit;

import java.io.File;

import org.bukkit.Location;

import com.sk89q.worldedit.CuboidClipboard;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldVector;
import com.sk89q.worldedit.bukkit.BukkitWorld;

public class WorldEditIntegrationLegacy extends WorldEditIntegration {

	// base
	public WorldEditIntegrationLegacy(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void pasteSchematic(Location location, File schematicFile) throws Throwable {
		BukkitWorld world = new BukkitWorld(location.getWorld());
		EditSession es = EditSession.class.getDeclaredConstructor(BukkitWorld.class, int.class).newInstance(world, 999999999);
		CuboidClipboard cc = CuboidClipboard.loadSchematic(schematicFile);
		WorldVector vector = WorldVector.class.getDeclaredConstructor(BukkitWorld.class, double.class, double.class, double.class).newInstance(world, location.getX(), location.getY(), location.getZ());
		cc.paste(es, vector, false);
		/*BukkitWorld world = new BukkitWorld(location.getWorld());
		EditSession es = new EditSession(world, 999999999);
		CuboidClipboard cc = CuboidClipboard.loadSchematic(schematicFile);
		cc.paste(es, new WorldVector(world, location.getX(), location.getY(), location.getZ()), false);*/
	}

}
