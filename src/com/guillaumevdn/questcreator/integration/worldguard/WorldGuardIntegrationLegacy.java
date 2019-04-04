package com.guillaumevdn.questcreator.integration.worldguard;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import com.guillaumevdn.questcreator.QuestCreator;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import com.guillaumevdn.gcore.lib.util.Pair;

public class WorldGuardIntegrationLegacy extends WorldGuardIntegration {

	// base
	private WorldGuardPlugin worldGuard;

	public WorldGuardIntegrationLegacy(String pluginName) {
		super(pluginName);
		this.worldGuard = (WorldGuardPlugin) Bukkit.getPluginManager().getPlugin("WorldGuard");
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
		ProtectedRegion region = worldGuard.getRegionContainer().get(world).getRegion(regionId);
		return region == null ? null : new Pair<Location, Location>(new Location(world, region.getMinimumPoint().getX(), region.getMinimumPoint().getY(), region.getMinimumPoint().getZ()),
				new Location(world, region.getMaximumPoint().getX(), region.getMaximumPoint().getY(), region.getMaximumPoint().getZ()));
	}

	@Override
	public boolean isLocInRegion(Location location, World regionWorld, String regionId) {
		for (ProtectedRegion region : worldGuard.getRegionManager(regionWorld).getApplicableRegions(location)) {
			if (region.getId().equals(regionId)) {
				return true;
			}
		}
		return false;
	}

}
