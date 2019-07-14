package com.guillaumevdn.questcreator.integration.worldedit;

import java.io.File;
import java.io.FileInputStream;

import org.bukkit.Location;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitWorld;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;

public class WorldEditUtils113 implements WorldEditUtils {

	// methods
	@Override
	public void pasteSchematic(Location location, File schematicFile) throws Throwable {
		//Bukkit.getLogger().info("Attempting to paste " + schematicFile + " at " + Utils.serializeWXYZLocation(location));
		BukkitWorld world = new BukkitWorld(location.getWorld());
		ClipboardFormat format = ClipboardFormats.findByFile(schematicFile);
		ClipboardReader reader = format.getReader(new FileInputStream(schematicFile));
		Clipboard clipboard = reader.read();
		EditSession session = WorldEdit.getInstance().getEditSessionFactory().getEditSession(world, -1);
		Operation operation = new ClipboardHolder(clipboard)
				.createPaste(session)
				.to(BlockVector3.at(location.getBlockX(), location.getBlockY(), location.getBlockZ()))
				.ignoreAirBlocks(false)
				.build();
		Operations.complete(operation);
		session.flushSession();
		//Bukkit.getLogger().info("-complete");
	}

}
