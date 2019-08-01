package com.guillaumevdn.questcreator.util.parseable.container;

import java.util.Collection;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPLocation;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPWorld;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;

public class CPLocation extends ContainerParseable {

	// base
	private PPLocation base = addComponent(new PPLocation("base", this, null, false, 0, EditorGUI.ICON_LOCATION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_BASELORE.getLines()));
	private PPDouble near = addComponent(new PPDouble("near", this, "0", 0d, Double.MAX_VALUE, false, 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_NEARLORE.getLines()));
	private PPDouble away = addComponent(new PPDouble("away", this, "0", 0d, Double.MAX_VALUE, false, 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_AWAYLORE.getLines()));
	private PPLocation bound = addComponent(new PPLocation("bound", this, null, false, 3, EditorGUI.ICON_LOCATION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_BOUNDLORE.getLines()));
	private PPWorld world = addComponent(new PPWorld("world", this, null, false, 4, EditorGUI.ICON_WORLD, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDLORE.getLines()));
	private PPString worldguardRegion = addComponent(new PPString("worldguard_region", this, null, false, 6, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_LOCATION_WORLDGUARDREGIONLORE.getLines()));
	private CPPlayerRelativeLocation playerRelativeBase = addComponent(new CPPlayerRelativeLocation("player_relative_base", this, false, 7, EditorGUI.ICON_LOCATION, null));

	public CPLocation(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "location setting", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPLocation getBase() {
		return base;
	}

	public Location getBase(Player parser) {
		return base.getParsedValue(parser);
	}

	public PPDouble getNear() {
		return near;
	}

	public Double getNear(Player parser) {
		return near.getParsedValue(parser);
	}

	public PPDouble getAway() {
		return away;
	}

	public Double getAway(Player parser) {
		return away.getParsedValue(parser);
	}

	public PPLocation getBound() {
		return bound;
	}

	public Location getBound(Player parser) {
		return bound.getParsedValue(parser);
	}

	public PPWorld getWorld() {
		return world;
	}

	public World getWorld(Player parser) {
		return world.getParsedValue(parser);
	}

	public PPString getWorldguardRegion() {
		return worldguardRegion;
	}

	public String getWorldguardRegion(Player parser) {
		return worldguardRegion.getParsedValue(parser);
	}

	public CPPlayerRelativeLocation getPlayerRelativeBase() {
		return playerRelativeBase;
	}

	// load
	@Override
	public void load(ConfigData data) {
		super.load(data);
		if (!isValid()) {
			data.log("invalid combination of settings detected (known info :"
					+ "\nempty " + isEmpty()
					+ "\nworld " + isWorld()
					+ "\nbase " + isBase()
					+ "\nbase with near " + isBaseWithNear()
					+ "\nbase with away " + isBaseWithAway()
					+ "\nbase with bound " + isBaseWithBound()
					+ "\nworldguard region " + (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null)
					+ "\nplayer relative base " + isPlayerRelativeBase()
					+ "\nbase value " + base.getValue()
					+ "\nnear value " + near.getValue()
					+ "\naway value " + away.getValue()
					+ "\nbound value " + bound.getValue()
					+ "\nworld value " + world
					+ "\nworldguard region value " + worldguardRegion.getValue()
					+ "\nplayer relative base data " + playerRelativeBase.getLastData() + ", contain " + (playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains())
					+ ")");
		}
	}

	// methods
	public boolean isEmpty() {
		return base.getValue() == null
				&& (near.getValue() == null || near.getValue().isEmpty() || near.getValue().get(0).equals("0"))
				&& (away.getValue() == null || away.getValue().isEmpty() || away.getValue().get(0).equals("0"))
				&& bound.getValue() == null
				&& world.getValue() == null
				&& worldguardRegion.getValue() == null
				&& !(playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains());
	}

	public boolean isWorld() {
		return base.getValue() == null
				&& (near.getValue() == null || near.getValue().isEmpty() || near.getValue().get(0).equals("0"))
				&& (away.getValue() == null || away.getValue().isEmpty() || away.getValue().get(0).equals("0"))
				&& bound.getValue() == null
				&& world != null
				&& worldguardRegion.getValue() == null
				&& !(playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains());
	}

	public boolean isBase() {
		return base.getValue() != null
				&& (near.getValue() == null || near.getValue().isEmpty() || near.getValue().get(0).equals("0"))
				&& (away.getValue() == null || away.getValue().isEmpty() || away.getValue().get(0).equals("0"))
				&& bound.getValue() == null
				&& world.getValue() == null
				&& worldguardRegion.getValue() == null
				&& !(playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains());
	}

	public boolean isBaseWithNear() {
		return base.getValue() != null
				&& !(near.getValue() == null || near.getValue().isEmpty() || near.getValue().get(0).equals("0"))
				&& (away.getValue() == null || away.getValue().isEmpty() || away.getValue().get(0).equals("0"))
				&& bound.getValue() == null
				&& world.getValue() == null
				&& worldguardRegion.getValue() == null
				&& !(playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains());
	}

	public boolean isBaseWithAway() {
		return base.getValue() != null
				&& (near.getValue() == null || near.getValue().isEmpty() || near.getValue().get(0).equals("0"))
				&& !(away.getValue() == null || away.getValue().isEmpty() || away.getValue().get(0).equals("0"))
				&& bound.getValue() == null
				&& world.getValue() == null
				&& worldguardRegion.getValue() == null
				&& !(playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains());
	}

	public boolean isBaseWithBound() {
		return base.getValue() != null
				&& (near.getValue() == null || near.getValue().isEmpty() || near.getValue().get(0).equals("0"))
				&& (away.getValue() == null || away.getValue().isEmpty() || away.getValue().get(0).equals("0"))
				&& bound.getValue() != null
				&& world.getValue() == null
				&& worldguardRegion.getValue() == null
				&& !(playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains());
	}

	public boolean isWorldGuardRegion() {
		return base.getValue() == null
				&& (near.getValue() == null || near.getValue().isEmpty() || near.getValue().get(0).equals("0"))
				&& (away.getValue() == null || away.getValue().isEmpty() || away.getValue().get(0).equals("0"))
				&& bound.getValue() == null
				&& world != null
				&& worldguardRegion.getValue() != null
				&& !(playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains());
	}

	public boolean isPlayerRelativeBase() {
		return base.getValue() == null
				&& (near.getValue() == null || near.getValue().isEmpty() || near.getValue().get(0).equals("0"))
				&& (away.getValue() == null || away.getValue().isEmpty() || away.getValue().get(0).equals("0"))
				&& bound.getValue() == null
				&& world.getValue() == null
				&& worldguardRegion.getValue() == null
				&& (playerRelativeBase.getLastData() != null && playerRelativeBase.getLastData().contains());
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

	public boolean isValid(Player player, Player parser) {
		// invalid
		if (player == null || parser == null || !isValid()) {
			return false;
		}
		// empty
		if (isEmpty()) {
			return true;
		}
		// world
		if (isWorld()) {
			return player.getWorld().getName().equalsIgnoreCase(getWorld(player).getName());
		}
		// base
		if (isBase()) {
			double distance = Utils.distance(player.getLocation(), getBase(player));
			return distance < 0D ? false : distance < 3D;
		}
		// base with near
		if (isBaseWithNear()) {
			Location base = getBase(player);
			Double near = getNear(player);
			double distance = Utils.distance(player.getLocation(), base);
			return distance >= 0D && distance <= near;
		}
		// base with away
		if (isBaseWithAway()) {
			return Utils.distance(player.getLocation(), getBase(player)) >= getAway(player);
		}
		// base with extra bound
		if (isBaseWithBound()) {
			return Utils.isLocInArea(player.getLocation(), getBase(player), getBound(player));
		}
		// worldguard region
		if (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null) {
			World world = getWorld(player);
			return world.getName().equals(player.getWorld().getName())
					&& QuestCreator.inst().getIntegrationWorldGuard().isLocInRegion(player.getLocation(), world, getWorldguardRegion(player));
		}
		// unknown
		return false;
	}

	public boolean isValid(Location location, Player player, Player parser) {
		return isValid(location, true, player, parser);
	}

	public boolean isValid(Location location, boolean coordEqualsForBases, Player player, Player parser) {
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
			return location.getWorld().getName().equalsIgnoreCase(getWorld(parser).getName());
		}
		// base
		if (isBase()) {
			double distance = Utils.distance(location, getBase(parser));
			return distance < 0D ? false : distance < 3D;
		}
		// base with near
		if (isBaseWithNear()) {
			double distance = Utils.distance(location, getBase(parser));
			Double near = getNear(parser);
			return distance >= 0D && distance <= near;
		}
		// base with away
		if (isBaseWithAway()) {
			return Utils.distance(location, getBase(parser)) >= getAway(parser);
		}
		// base with extra bound
		if (isBaseWithBound()) {
			return Utils.isLocInArea(location, getBase(parser), getBound(parser));
		}
		// worldguard region
		if (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null) {
			World world = getWorld(parser);
			return world.getName().equals(location.getWorld().getName())
					&& QuestCreator.inst().getIntegrationWorldGuard().isLocInRegion(location, world, getWorldguardRegion(parser));
		}
		// player relative base
		if (isPlayerRelativeBase() && player != null) {
			Location relativeBase = getPlayerRelativeBase().getParsedValue(player, parser);
			return coordEqualsForBases ? Utils.coordsEquals(location, relativeBase) : Utils.distance(location, relativeBase) < 3D;
		}
		// unknown
		return false;
	}

	public Location getLocationOrRandom(Player player, Collection<Player> allPlayers, Player parser) {
		// base
		if (isBase()) {
			return getBase(parser);
		}
		// base with near
		if (isBaseWithNear()) {
			Location base = getBase(parser);
			double near = getNear(parser);
			// https://gamedev.stackexchange.com/questions/26713/calculate-random-points-pixel-within-a-circle-image
			double angle = Utils.RANDOM.nextDouble() * Math.PI * 2D;
			double radius = Math.sqrt(Utils.RANDOM.nextDouble() * near);
			int x = (int) (base.getX() + radius * Math.cos(angle));
			int z = (int) (base.getZ() + radius * Math.sin(angle));
			return base.getWorld().getBlockAt(x, base.getWorld().getHighestBlockYAt(x, z), z).getLocation();
		}
		// base with extra bound
		if (isBaseWithBound()) {
			return getRandomInArea(getBase(parser), getBound(parser));
		}
		// worldguard region
		if (isWorldGuardRegion() && QuestCreator.inst().getIntegrationWorldGuard() != null) {
			World world = getWorld(parser);
			String worldguardRegion = getWorldguardRegion(parser);
			Pair<Location, Location> bounds = QuestCreator.inst().getIntegrationWorldGuard().getRegionBounds(world, worldguardRegion);
			return bounds == null ? null : getRandomInArea(bounds.getA(), bounds.getB());
		}
		// player relative base
		if (isPlayerRelativeBase() && player != null && allPlayers != null) {
			CPPlayerRelativeLocation playerRelativeBase = getPlayerRelativeBase();
			return playerRelativeBase.getParsedValue(playerRelativeBase.getRandomPlayer(parser) ? player : Utils.randomColl(allPlayers), parser);
		}
		// invalid
		return null;
	}

	public Location getLocationCenter(Player parser) {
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
			World world = getWorld(parser);
			return world.getSpawnLocation() == null ? new Location(world, 0, world.getHighestBlockYAt(0, 0) + 1, 0) : world.getSpawnLocation();
		}
		// base, base with near, base with away
		if (isBase() || isBaseWithNear() || isBaseWithAway()) {
			return getBase(parser);
		}
		// base with extra bound
		if (isBaseWithBound()) {
			Location base = getBase(parser);
			Location bound = getBound(parser);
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
			Pair<Location, Location> bounds = QuestCreator.inst().getIntegrationWorldGuard().getRegionBounds(getWorld(parser), getWorldguardRegion(parser));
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
		if (isPlayerRelativeBase() && parser != null) {
			return getPlayerRelativeBase().getParsedValue(parser, parser);
		}
		// unknown
		return null;
	}

	public Location getClosestLocationFor(Player player, Player parser) {
		// invalid
		if (!canGetClosest()) {
			return null;
		}
		// world
		if (isWorld()) {
			World world = getWorld(parser);
			return world == null ? null : world.equals(player.getWorld()) ? player.getLocation() : null;
		}
		// base
		if (isBase()) {
			return getBase(parser);
		}
		// base with near
		if (isBaseWithNear()) {
			Location loc = player.getLocation();
			/*// inside
			double distance = Utils.distance(loc, base);
			if (distance < 0D) return null;
			if (distance <= near) return loc;*/
			// outside
			Location base = getBase(parser);
			return base == null ? null : getClosestCircleEdgePoint(base, getNear(parser), loc);
		}
		// base with away
		if (isBaseWithAway()) {
			Location loc = player.getLocation();
			/*// outside
			double distance = Utils.distance(loc, base);
			if (distance < 0D) return null;
			if (distance >= away) return loc;*/
			// inside
			Location base = getBase(parser);
			return base == null ? null : getClosestCircleEdgePoint(base, getAway(parser), loc);
		}
		// TODO : find closest point for this instead of center
		// base with extra bound
		if (isBaseWithBound()) {
			Location base = getBase(parser);
			Location bound = getBound(parser);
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
			Pair<Location, Location> bounds = QuestCreator.inst().getIntegrationWorldGuard().getRegionBounds(getWorld(parser), getWorldguardRegion(parser));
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

	public double getRemainingDistanceFor(Player player, Player parser) {
		Location closest = getClosestLocationFor(player, parser);
		if (closest == null) {
			return -1D;
		} else {
			return Utils.distance(closest, parser.getLocation());
		}
	}

	// clone
	protected CPLocation() {
		super();
	}

	@Override
	public CPLocation clone() {
		return (CPLocation) super.clone();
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
