package be.pyrrh4.questcreator.loadable.setting.complex;

import java.util.Collection;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorCallback;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorItem;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingLocation;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingWorld;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Pair;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.loadable.QCLoadable;

public class LocationSetting extends QCLoadable<LocationSetting> implements Cloneable {

	// bases
	public LocationSetting(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
		registerSetting(new SettingLocation("base", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_BASELORE.getLines()));
		registerSetting(new SettingDouble("near", "0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_NEARLORE.getLines()));
		registerSetting(new SettingDouble("away", "0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_AWAYLORE.getLines()));
		registerSetting(new SettingLocation("bound", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_BOUNDLORE.getLines()));
		registerSetting(new SettingWorld("world", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDLORE.getLines()));
		registerSetting(new SettingString("worldguard_region", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDGUARDREGIONLORE.getLines()));
		registerSetting(new PlayerRelativeLocation(this, "player_relative_base", false, EditorGUI.ICON_LOCATION, null));
	}

	// copy
	/** Copy settings to the specified object */
	public void copySettings(LocationSetting other) {
		other.getSettingLocation("base").setValue(getSettingLocation("base").getValue());
		other.getSettingDouble("near").setValue(getSettingDouble("near").getValue());
		other.getSettingDouble("away").setValue(getSettingDouble("away").getValue());
		other.getSettingLocation("bound").setValue(getSettingLocation("bound").getValue());
		other.getSettingWorld("world").setValue(getSettingWorld("world").getValue());
		other.getSettingString("worldguard_region").setValue(getSettingString("worldguard_region").getValue());
		getLoadSetting("player_relative_base", PlayerRelativeLocation.class).copySettings(other.getLoadSetting("player_relative_base", PlayerRelativeLocation.class));
	}

	// get
	public Location getBase(Player parsing) {
		return getSettingLocation("base").getParsed(parsing);
	}

	public Double getNear(Player parsing) {
		return getSettingDouble("near").getParsed(parsing);
	}

	public Double getAway(Player parsing) {
		return getSettingDouble("near").getParsed(parsing);
	}

	public Location getBound(Player parsing) {
		return getSettingLocation("bound").getParsed(parsing);
	}

	public World getWorld(Player parsing) {
		return getSettingWorld("world").getParsed(parsing);
	}

	public String getWorldguardRegion(Player parsing) {
		return getSettingString("worldguard_region").getParsed(parsing);
	}

	public PlayerRelativeLocation getPlayerRelativeBase() {
		return getLoadSetting("player_relative_base", PlayerRelativeLocation.class);
	}

	// overriden
	@Override
	public void loadSettings(YMLConfiguration config, String configRoot) {
		super.loadSettings(config, configRoot);
		if (!isValid()) {
			loadResult().setError("invalid combination for setting of type '" + Utils.separateOnCaps(getClass().getSimpleName()) + "' at '" + configRoot + "'", true, true);
		}
	}

	@Override
	public EditorGUI loadEditorInitialize(EditorGUI parent, String name, final EditorCallback onModif) {
		// initialize GUI
		final EditorGUI gui = super.loadEditorInitialize(parent, name, onModif);
		// add delete icon
		gui.setPersistentItem(new EditorItem("delete", 46, Mat.TNT_MINECART, PCLocale.GUI_GENERIC_EDITORITEMDELETESELF.getLine(), PCLocale.GUI_GENERIC_EDITORITEMDELETESELFLORE.getLines()) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				loadReset();
				onModif.callback();
				gui.open(player);
			}
		});
		// return
		return gui;
	}

	// methods
	public boolean isEmpty() {
		return getSettingLocation("base").getValue() == null
				&& (getSettingDouble("near").getValue() == null || getSettingDouble("near").getValue().equals("0"))
				&& (getSettingDouble("away").getValue() == null || getSettingDouble("away").getValue().equals("0"))
				&& getSettingLocation("bound").getValue() == null
				&& getSettingWorld("world").getValue() == null
				&& getSettingString("worldguard_region").getValue() == null
				&& getLoadSetting("player_relative_base", PlayerRelativeLocation.class).isEmpty();
	}

	public boolean isWorld() {
		return getSettingLocation("base").getValue() == null
				&& (getSettingDouble("near").getValue() == null || getSettingDouble("near").getValue().equals("0"))
				&& (getSettingDouble("away").getValue() == null || getSettingDouble("away").getValue().equals("0"))
				&& getSettingLocation("bound").getValue() == null
				&& getSettingWorld("world").getValue() != null
				&& getSettingString("worldguard_region").getValue() == null
				&& getLoadSetting("player_relative_base", PlayerRelativeLocation.class).isEmpty();
	}

	public boolean isBase() {
		return getSettingLocation("base").getValue() != null
				&& (getSettingDouble("near").getValue() == null || getSettingDouble("near").getValue().equals("0"))
				&& (getSettingDouble("away").getValue() == null || getSettingDouble("away").getValue().equals("0"))
				&& getSettingLocation("bound").getValue() == null
				&& getSettingWorld("world").getValue() == null
				&& getSettingString("worldguard_region").getValue() == null
				&& getLoadSetting("player_relative_base", PlayerRelativeLocation.class).isEmpty();
	}

	public boolean isBaseWithNear() {
		return getSettingLocation("base").getValue() != null
				&& !(getSettingDouble("near").getValue() == null || getSettingDouble("near").getValue().equals("0"))
				&& (getSettingDouble("away").getValue() == null || getSettingDouble("away").getValue().equals("0"))
				&& getSettingLocation("bound").getValue() == null
				&& getSettingWorld("world").getValue() == null
				&& getSettingString("worldguard_region").getValue() == null
				&& getLoadSetting("player_relative_base", PlayerRelativeLocation.class).isEmpty();
	}

	public boolean isBaseWithAway() {
		return getSettingLocation("base").getValue() != null
				&& (getSettingDouble("near").getValue() == null || getSettingDouble("near").getValue().equals("0"))
				&& !(getSettingDouble("away").getValue() == null || getSettingDouble("away").getValue().equals("0"))
				&& getSettingLocation("bound").getValue() == null
				&& getSettingWorld("world").getValue() == null
				&& getSettingString("worldguard_region").getValue() == null
				&& getLoadSetting("player_relative_base", PlayerRelativeLocation.class).isEmpty();
	}

	public boolean isBaseWithBound() {
		return getSettingLocation("base").getValue() != null
				&& (getSettingDouble("near").getValue() == null || getSettingDouble("near").getValue().equals("0"))
				&& (getSettingDouble("away").getValue() == null || getSettingDouble("away").getValue().equals("0"))
				&& getSettingLocation("bound").getValue() != null
				&& getSettingWorld("world").getValue() == null
				&& getSettingString("worldguard_region").getValue() == null
				&& getLoadSetting("player_relative_base", PlayerRelativeLocation.class).isEmpty();
	}

	public boolean isWorldGuardRegion() {
		return getSettingLocation("base").getValue() == null
				&& (getSettingDouble("near").getValue() == null || getSettingDouble("near").getValue().equals("0"))
				&& (getSettingDouble("away").getValue() == null || getSettingDouble("away").getValue().equals("0"))
				&& getSettingLocation("bound").getValue() == null
				&& getSettingWorld("world").getValue() != null
				&& getSettingString("worldguard_region").getValue() != null
				&& getLoadSetting("player_relative_base", PlayerRelativeLocation.class).isEmpty();
	}

	public boolean isPlayerRelativeBase() {
		return getSettingLocation("base").getValue() == null
				&& (getSettingDouble("near").getValue() == null || getSettingDouble("near").getValue().equals("0"))
				&& (getSettingDouble("away").getValue() == null || getSettingDouble("away").getValue().equals("0"))
				&& getSettingLocation("bound").getValue() == null
				&& getSettingWorld("world").getValue() == null
				&& getSettingString("worldguard_region").getValue() == null
				&& !getLoadSetting("player_relative_base", PlayerRelativeLocation.class).isEmpty();
	}

	public boolean isValid() {
		return isEmpty()
				|| isWorld()
				|| isBase()
				|| isBaseWithNear()
				|| isBaseWithAway()
				|| isBaseWithBound()
				|| (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null)
				|| isPlayerRelativeBase()
				;
	}

	public boolean canGetRandom() {
		return isBase()
				|| isBaseWithNear()
				|| isBaseWithBound()
				|| (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null)
				|| isPlayerRelativeBase()
				;
	}

	public boolean canGetClosest() {
		return isWorld()
				|| isBase()
				|| isBaseWithNear()
				|| isBaseWithAway()
				|| isBaseWithBound()
				|| (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null);
	}

	public boolean isValid(Player player, Player parsingPlayer) {
		// invalid
		if (player == null || parsingPlayer == null || !isValid()) {
			return false;
		}
		// empty
		if (isEmpty()) {
			return true;
		}
		// world
		if (isWorld()) {
			return player.getWorld().getName().equalsIgnoreCase(getSettingWorld("world").getParsed(player).getName());
		}
		// base
		if (isBase()) {
			double distance = Utils.distance(player.getLocation(), getSettingLocation("base").getParsed(player));
			return distance < 0D ? false : distance < 3D;
		}
		// base with near
		if (isBaseWithNear()) {
			Location base = getSettingLocation("base").getParsed(player);
			Double near = getSettingDouble("near").getParsed(player);
			double distance = Utils.distance(player.getLocation(), base);
			return distance >= 0D && distance <= near;
		}
		// base with away
		if (isBaseWithAway()) {
			return Utils.distance(player.getLocation(), getSettingLocation("base").getParsed(player)) >= getSettingDouble("away").getParsed(player);
		}
		// base with extra bound
		if (isBaseWithBound()) {
			return Utils.isLocInArea(player.getLocation(), getSettingLocation("base").getParsed(player), getSettingLocation("bound").getParsed(player));
		}
		// worldguard region
		if (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null) {
			World world = getSettingWorld("world").getParsed(player);
			return world.getName().equals(player.getWorld().getName())
					&& QuestCreator.inst().getIntegrationWorldGuard().isLocInRegion(player.getLocation(), world, getSettingString("worldguard_region").getParsed(player));
		}
		// unknown
		return false;
	}

	public boolean isValid(Player basePlayer, Location location) {
		return isValid(basePlayer, location, true);
	}

	public boolean isValid(Player basePlayer, Location location, boolean coordEqualsForBases) {
		// invalid
		if (location == null || !isValid()) {
			return false;
		}
		// empty
		if (isEmpty()) {
			return true;
		}
		// world
		if (isWorld()) {
			return location.getWorld().getName().equalsIgnoreCase(getSettingWorld("world").getParsed(basePlayer).getName());
		}
		// base
		if (isBase()) {
			double distance = Utils.distance(location, getSettingLocation("base").getParsed(basePlayer));
			return distance < 0D ? false : distance < 3D;
		}
		// base with near
		if (isBaseWithNear()) {
			double distance = Utils.distance(location, getSettingLocation("base").getParsed(basePlayer));
			Double near = getSettingDouble("near").getParsed(basePlayer);
			return distance >= 0D && distance <= near;
		}
		// base with away
		if (isBaseWithAway()) {
			return Utils.distance(location, getSettingLocation("base").getParsed(basePlayer)) >= getSettingDouble("away").getParsed(basePlayer);
		}
		// base with extra bound
		if (isBaseWithBound()) {
			return Utils.isLocInArea(location, getSettingLocation("base").getParsed(basePlayer), getSettingLocation("bound").getParsed(basePlayer));
		}
		// worldguard region
		if (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null) {
			World world = getSettingWorld("world").getParsed(basePlayer);
			return world.getName().equals(location.getWorld().getName())
					&& QuestCreator.inst().getIntegrationWorldGuard().isLocInRegion(location, world, getSettingString("worldguard_region").getParsed(basePlayer));
		}
		// player relative base
		if (isPlayerRelativeBase() && basePlayer != null) {
			Location relativeBase = getLoadSetting("player_relative_base", PlayerRelativeLocation.class).getFor(basePlayer);
			return coordEqualsForBases ? Utils.coordsEquals(location, relativeBase) : Utils.distance(location, relativeBase) < 3D;
		}
		// unknown
		return false;
	}

	public Location getLocationOrRandom(Player basePlayer, Collection<Player> allBasePlayers) {
		// base
		if (isBase()) {
			return getSettingLocation("base").getParsed(basePlayer);
		}
		// base with near
		if (isBaseWithNear()) {
			Location base = getSettingLocation("base").getParsed(basePlayer);
			double near = getSettingDouble("near").getParsed(basePlayer);
			// https://gamedev.stackexchange.com/questions/26713/calculate-random-points-pixel-within-a-circle-image
			double angle = Utils.RANDOM.nextDouble() * Math.PI * 2D;
			double radius = Math.sqrt(Utils.RANDOM.nextDouble() * near);
			int x = (int) (base.getX() + radius * Math.cos(angle));
			int z = (int) (base.getZ() + radius * Math.sin(angle));
			return base.getWorld().getBlockAt(x, base.getWorld().getHighestBlockYAt(x, z), z).getLocation();
		}
		// base with extra bound
		if (isBaseWithBound()) {
			return getRandomInArea(getSettingLocation("base").getParsed(basePlayer), getSettingLocation("bound").getParsed(basePlayer));
		}
		// worldguard region
		if (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null) {
			World world = getSettingWorld("world").getParsed(basePlayer);
			String worldguardRegion = getSettingString("worldguard_region").getParsed(basePlayer);
			Pair<Location, Location> bounds = QuestCreator.inst().getIntegrationWorldGuard().getRegionBounds(world, worldguardRegion);
			return bounds == null ? null : getRandomInArea(bounds.getA(), bounds.getB());
		}
		// player relative base
		if (isPlayerRelativeBase() && basePlayer != null && allBasePlayers != null) {
			PlayerRelativeLocation playerRelativeBase = getLoadSetting("player_relative_base", PlayerRelativeLocation.class);
			return playerRelativeBase.getFor(playerRelativeBase.getRandomPlayer(basePlayer) ? basePlayer : Utils.randomColl(allBasePlayers));
		}
		// invalid
		return null;
	}

	public Location getLocationCenter(Player basePlayer) {
		// invalid
		if (!isValid()) {
			return null;
		}
		// empty
		if (isEmpty()) {
			return null;
		}
		// world
		if (isWorld()) {
			World world = getSettingWorld("world").getParsed(basePlayer);
			return world.getSpawnLocation() == null ? new Location(world, 0, world.getHighestBlockYAt(0, 0) + 1, 0) : world.getSpawnLocation();
		}
		// base, base with near, base with away
		if (isBase() || isBaseWithNear() || isBaseWithAway()) {
			return getSettingLocation("base").getParsed(basePlayer);
		}
		// base with extra bound
		if (isBaseWithBound()) {
			Location base = getSettingLocation("base").getParsed(basePlayer);
			Location bound = getSettingLocation("bound").getParsed(basePlayer);
			if (base == null || bound == null) return null;
			World world = base.getWorld();
			double x1 = base.getX(), z1 = base.getZ();
			double x2 = bound.getX(), z2 = bound.getZ();
			double minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
			double minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
			int x = (int) (minX + ((maxX - minX) / 2D));
			int z = (int) (minZ + ((maxZ - minZ) / 2D));
			return world.getBlockAt(x, world.getHighestBlockYAt(x, z) + 1, z).getLocation();
		}
		// worldguard region
		if (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null) {
			Pair<Location, Location> bounds = QuestCreator.inst().getIntegrationWorldGuard().getRegionBounds(getSettingWorld("world").getParsed(basePlayer), getSettingString("worldguard_region").getParsed(basePlayer));
			Location base = bounds.getA(), bound = bounds.getB();
			World world = base.getWorld();
			double x1 = base.getX(), z1 = base.getZ();
			double x2 = bound.getX(), z2 = bound.getZ();
			double minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
			double minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
			int x = (int) ((maxX - minX) / 2D), z = (int) ((maxZ - minZ) / 2D);
			return world.getBlockAt(x, world.getHighestBlockYAt(x, z) + 1, z).getLocation();
		}
		// player relative base
		if (isPlayerRelativeBase() && basePlayer != null) {
			return getLoadSetting("player_relative_base", PlayerRelativeLocation.class).getFor(basePlayer);
		}
		// unknown
		return null;
	}

	public Location getClosestLocationFor(Player basePlayer) {
		// invalid
		if (!canGetClosest()) {
			return null;
		}
		// world
		if (isWorld()) {
			World world = getSettingWorld("world").getParsed(basePlayer);
			return world == null ? null : world.equals(basePlayer.getWorld()) ? basePlayer.getLocation() : null;
		}
		// base
		if (isBase()) {
			return getSettingLocation("base").getParsed(basePlayer);
		}
		// base with near
		if (isBaseWithNear()) {
			Location loc = basePlayer.getLocation();
			/*// inside
			double distance = Utils.distance(loc, base);
			if (distance < 0D) return null;
			if (distance <= near) return loc;*/
			// outside
			Location base = getSettingLocation("base").getParsed(basePlayer);
			return base == null ? null : getClosestCircleEdgePoint(base, getSettingDouble("near").getParsed(basePlayer), loc);
		}
		// base with away
		if (isBaseWithAway()) {
			Location loc = basePlayer.getLocation();
			/*// outside
			double distance = Utils.distance(loc, base);
			if (distance < 0D) return null;
			if (distance >= away) return loc;*/
			// inside
			Location base = getSettingLocation("base").getParsed(basePlayer);
			return base == null ? null : getClosestCircleEdgePoint(base, getSettingDouble("away").getParsed(basePlayer), loc);
		}
		// TODO : find closest point for this instead of center
		// base with extra bound
		if (isBaseWithBound()) {
			Location base = getSettingLocation("base").getParsed(basePlayer);
			Location bound = getSettingLocation("bound").getParsed(basePlayer);
			if (base == null || bound == null) return null;
			World world = base.getWorld();
			double x1 = base.getX(), z1 = base.getZ();
			double x2 = bound.getX(), z2 = bound.getZ();
			double minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
			double minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
			int x = (int) (minX + ((maxX - minX) / 2D));
			int z = (int) (minZ + ((maxZ - minZ) / 2D));
			return world.getBlockAt(x, world.getHighestBlockYAt(x, z) + 1, z).getLocation();
		}
		// TODO : find closest point for this instead of center
		// worldguard region
		if (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null) {
			Pair<Location, Location> bounds = QuestCreator.inst().getIntegrationWorldGuard().getRegionBounds(getSettingWorld("world").getParsed(basePlayer), getSettingString("worldguard_region").getParsed(basePlayer));
			Location base = bounds.getA(), bound = bounds.getB();
			World world = base.getWorld();
			double x1 = base.getX(), z1 = base.getZ();
			double x2 = bound.getX(), z2 = bound.getZ();
			double minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
			double minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
			int x = (int) ((maxX - minX) / 2D), z = (int) ((maxZ - minZ) / 2D);
			return world.getBlockAt(x, world.getHighestBlockYAt(x, z) + 1, z).getLocation();
		}
		// unknown
		return null;
	}

	public double getRemainingDistanceFor(Player basePlayer) {
		Location closest = getClosestLocationFor(basePlayer);
		if (closest == null) {
			return -1D;
		} else {
			return Utils.distance(closest, basePlayer.getLocation());
		}
	}

	// overriden methods
	@Override
	public LocationSetting clone() {
		LocationSetting clone = new LocationSetting(loadParent(), getId(), loadMandatory(), loadIcon(), Utils.asList(loadDescription()));
		clone.getSettingLocation("base").setValue(getSettingLocation("base").getValue());
		clone.getSettingDouble("near").setValue(getSettingDouble("near").getValue());
		clone.getSettingDouble("away").setValue(getSettingDouble("away").getValue());
		clone.getSettingLocation("bound").setValue(getSettingLocation("bound").getValue());
		clone.getSettingWorld("world").setValue(getSettingWorld("world").getValue());
		clone.getSettingString("worldguard_region").setValue(getSettingString("worldguard_region").getValue());
		clone.getLoadSettings().remove("player_relative_base");
		clone.registerSetting(getLoadSetting("player_relative_base", PlayerRelativeLocation.class).clone());
		return clone;
	}

	// static methods
	private static Location getRandomInArea(Location p1, Location p2) {
		double x1 = p1.getX(), y1 = p1.getY(), z1 = p1.getZ();
		double x2 = p2.getX(), y2 = p2.getY(), z2 = p2.getZ();
		double minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
		double minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
		double minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
		return p1.getWorld().getBlockAt((int) Utils.randomDouble(minX, maxX), (int) Utils.randomDouble(minY, maxY), (int) Utils.randomDouble(minZ, maxZ)).getLocation();
	}

	// https://math.stackexchange.com/questions/127613/closest-point-on-circle-edge-from-point-outside-inside-the-circle
	private static Location getClosestCircleEdgePoint(Location center, double radius, Location loc) {
		double dist = Math.sqrt(Math.pow(center.getX() - loc.getX(), 2D) + Math.pow(center.getY() - loc.getY(), 2D) + Math.pow(center.getZ() - loc.getZ(), 2D));
		double x = center.getX() + radius * ((loc.getX() - center.getX()) / dist);
		double y = center.getY() + radius * ((loc.getY() - center.getY()) / dist);
		double z = center.getZ() + radius * ((loc.getZ() - center.getZ()) / dist);
		return new Location(loc.getWorld(), x, y, z);
	}

	// need
	public static enum Need {
		REQUIRED,
		OPTIONAL,
		USELESS;
	}

}
