package be.pyrrh4.questcreator.integration.worldguard;

import org.bukkit.Location;
import org.bukkit.World;

import be.pyrrh4.pyrcore.lib.integration.PluginIntegration;
import be.pyrrh4.pyrcore.lib.util.Pair;

public abstract class WorldGuardIntegration extends PluginIntegration {

	// base
	public WorldGuardIntegration(String pluginName) {
		super(pluginName);
	}

	// abstract methods
	public abstract Pair<Location, Location> getRegionBounds(World world, String regionId);
	public abstract boolean isLocInRegion(Location location, World regionWorld, String regionId);

}
