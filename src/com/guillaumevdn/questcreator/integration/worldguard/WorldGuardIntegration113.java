package com.guillaumevdn.questcreator.integration.worldguard;

import java.util.Collection;

import org.bukkit.Location;
import org.bukkit.World;

import com.guillaumevdn.questcreator.QuestCreator;

import com.guillaumevdn.gcore.lib.util.Pair;

public class WorldGuardIntegration113 extends WorldGuardIntegration {

	// base
	public WorldGuardIntegration113(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// register
		QuestCreator.inst().setIntegrationWorldGuard(this);
	}

	@Override
	public void disable() {
		// unregister
		QuestCreator.inst().setIntegrationWorldGuard(null);
	}

	@Override
	public Pair<Location, Location> getRegionBounds(World world, String regionId) {
		try {
			Object wgInstance = Class.forName("com.sk89q.worldguard.WorldGuard").getMethod("getInstance").invoke(null);
			Object wgPlatform = wgInstance.getClass().getMethod("getPlatform").invoke(wgInstance);
			Object rgContainer = wgPlatform.getClass().getMethod("getRegionContainer").invoke(wgPlatform);
			Object bukkitWorld = Class.forName("com.sk89q.worldedit.bukkit.BukkitWorld").getConstructor(Class.forName("org.bukkit.World")).newInstance(world);
			Object rgContainerInstance = rgContainer.getClass().getMethod("get", Class.forName("com.sk89q.worldedit.world.World")).invoke(rgContainer, bukkitWorld);
			Object region = rgContainerInstance.getClass().getMethod("getRegion", String.class).invoke(rgContainerInstance, regionId);
			if (region == null) {
				return null;
			}
			Object regionMin = region.getClass().getMethod("getMinimumPoint").invoke(region);
			Object regionMax = region.getClass().getMethod("getMaximumPoint").invoke(region);
			Location min = new Location(world,
					(double) regionMin.getClass().getMethod("getX").invoke(regionMin),
					(double) regionMin.getClass().getMethod("getY").invoke(regionMin),
					(double) regionMin.getClass().getMethod("getZ").invoke(regionMin));
			Location max = new Location(world,
					(double) regionMax.getClass().getMethod("getX").invoke(regionMax),
					(double) regionMax.getClass().getMethod("getY").invoke(regionMax),
					(double) regionMax.getClass().getMethod("getZ").invoke(regionMax));
			return new Pair<Location, Location>(min, max);
		} catch (Throwable exception) {
			exception.printStackTrace();
			return null;
		}
	}

	@Override
	public boolean isLocInRegion(Location location, World regionWorld, String regionId) {
		if (!location.getWorld().equals(regionWorld)) {
			return false;
		}
		try {
			Object wgInstance = Class.forName("com.sk89q.worldguard.WorldGuard").getMethod("getInstance").invoke(null);
			Object wgPlatform = wgInstance.getClass().getMethod("getPlatform").invoke(wgInstance);
			Object rgContainer = wgPlatform.getClass().getMethod("getRegionContainer").invoke(wgPlatform);
			Object bukkitWorld = Class.forName("com.sk89q.worldedit.bukkit.BukkitWorld").getConstructor(Class.forName("org.bukkit.World")).newInstance(regionWorld);
			Object rgContainerInstance = rgContainer.getClass().getMethod("get", Class.forName("com.sk89q.worldedit.world.World")).invoke(rgContainer, bukkitWorld);
			Object vectorLocation = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter").getMethod("asBlockVector", Location.class).invoke(null, location);
			Object regionSet = rgContainerInstance.getClass().getMethod("getApplicableRegions", Class.forName("com.sk89q.worldedit.math.BlockVector3")).invoke(rgContainerInstance, vectorLocation);
			Collection<?> regions = (Collection<?>) regionSet.getClass().getMethod("getRegions").invoke(regionSet);
			for (Object region : regions) {
				String id = (String) region.getClass().getMethod("getId").invoke(region);
				if (id.equalsIgnoreCase(regionId)) {
					return true;
				}
			}
			return false;
		} catch (Throwable exception) {
			exception.printStackTrace();
			return false;
		}
	}

}
