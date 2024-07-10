package com.guillaumevdn.questcreator.data;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

/**
 * @author GuillaumeVDN
 */
public final class ChunkPos {

	private String world;
	private int x;
	private int z;

	public ChunkPos(String world, int x, int z) {
		this.world = world;
		this.x = x;
		this.z = z;
	}

	public String getWorld() {
		return world;
	}

	public int getX() {
		return x;
	}

	public int getZ() {
		return z;
	}

	@Override
	public String toString() {
		return world + "_" + x + "_" + z;
	}

	@Override
	public int hashCode() {
		return Objects.hash(world, x, z);
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		if (this == obj)
			return true;
		if (!(obj instanceof ChunkPos))
			return false;
		ChunkPos other = (ChunkPos) obj;
		return world.equals(other.world) && x == other.x && z == other.z;
	}

	public static ChunkPos ofBlock(Location loc) {
		return ofBlock(loc.getWorld(), loc.getBlockX(), loc.getBlockZ());
	}

	public static ChunkPos ofBlock(Block block) {
		return ofBlock(block.getWorld(), block.getX(), block.getZ());
	}

	public static ChunkPos ofBlock(BlockState block) {
		return ofBlock(block.getWorld(), block.getX(), block.getZ());
	}

	public static ChunkPos ofBlock(World world, int x, int z) {
		return ofBlock(world.getName(), x, z);
	}

	public static ChunkPos ofBlock(String world, int x, int z) {
		return new ChunkPos(world, x >> 4, z >> 4);
	}

	public static ChunkPos fromString(String string) {
		int last = string.lastIndexOf('_');
		int beforeLast = string.lastIndexOf('_', last - 1);
		String world = string.substring(0, beforeLast);
		int x = Integer.parseInt(string.substring(beforeLast + 1, last));
		int z = Integer.parseInt(string.substring(last + 1));
		return new ChunkPos(world, x, z);
	}

}
