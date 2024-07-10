package com.guillaumevdn.questcreator.integration.gps;

import java.util.ArrayList;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.gps.object.GPSMode;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;
import com.live.bemmamin.gps.Vars;
import com.live.bemmamin.gps.api.GPSAPI;
import com.live.bemmamin.gps.api.events.GPSStartEvent;
import com.live.bemmamin.gps.api.events.GPSStopEvent;
import com.live.bemmamin.gps.api.events.GPSStopEvent.StopSource;
import com.live.bemmamin.gps.logic.GPSManager;
import com.live.bemmamin.gps.logic.Point;
import com.live.bemmamin.gps.playerdata.PlayerData;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceGPS extends IntegrationInstanceQC {

	private GPSAPI api = null;
	private RWWeakHashMap<Player, Pair<Quest, String>> active = new RWWeakHashMap<>(5, 1f);

	public IntegrationInstanceGPS(Integration integration) {
		super(integration);

		registerSerializer(Point.class, Point::getName, string -> GPSManager.getInstance().getPointByName(string));

		registerEvent(GPSStopEvent.class, event -> {
			if (active.containsKey(event.getPlayer())) {
				if (event.getStopSource().equals(StopSource.DESTINATION_REACHED)) {
					event.setCustomStopMessage("");
				} else {
					event.setCancelled(true);
				}
			}
		});
		registerEvent(GPSStartEvent.class, event -> {
			Pair<Quest, String> pair = active.get(event.getPlayer());
			if (pair != null && !pair.getB().equals(event.getDestinationPoint().getName())) {
				event.setCancelled(true);
			}
		});
		registerEvent(PlayerQuitEvent.class, event -> stopGPS(event.getPlayer()));
		registerEvent(PlayerChangedWorldEvent.class, event -> QuestUtilsFlow.updateGPSCompass(event.getPlayer()));
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		this.api = new GPSAPI(QuestCreator.inst());
		return true;
	}

	@Override
	public void deactivate() {
		for (Player player : active.copyKeys()) {
			stopGPS(player);
		}
		api.removeAllPoints();
		api = null;
		super.deactivate();
	}

	// ----- set/stop GPS
	public void setGPS(Player player, Quest quest, Location target, GPSMode mode) {
		// reloading or something
		if (api == null) {
			return;
		}

		// not toggled
		UserQC user = UserQC.cachedOrNull(player);
		if (user == null || !user.isGPSToggle()) {
			stopGPS(player);
			return;
		}

		// too close / invalid world
		final String dummyId = "questcreator_dummy_" + StringUtils.generateRandomAlphanumericString(10); // we do this so we can get the exact location that
																											// will be used by the GPS plugin ; I could do it
																											// myself but the internal behavior of GPS might
																											// change in the future so yeaahhhhh lame
		api.addPoint(dummyId, target.clone() /* it's modified directly in the API */);
		Point dummy = getPointById(dummyId);
		api.removePoint(dummyId);

		if (!player.getWorld().equals(target.getWorld()) || player.getLocation().distance(dummy.getLocation()) <= Vars.getInstance().getPointUpdateDistance()) {
			stopGPS(player);
			return;
		}

		// register custom point
		final String pointId = "questcreator_player_" + player.getName();
		api.removePoint(pointId);
		api.addPoint(pointId, target.clone() /* it's modified directly in the API */);

		// start GPS
		doStartGPS(player, quest, pointId, mode);
	}

	public void setGPS(Player player, Quest quest, String targetPointId, GPSMode mode) {

		// reloading or something
		if (api == null) {
			return;
		}

		// not toggled
		UserQC user = UserQC.cachedOrNull(player);
		if (user == null || !user.isGPSToggle()) {
			stopGPS(player);
			return;
		}

		// invalid point / too close / invalid world
		Point point = getPointById(targetPointId);
		if (point == null || !player.getWorld().equals(point.getLocation().getWorld())
				|| player.getLocation().distance(point.getLocation()) <= Vars.getInstance().getPointUpdateDistance()) {
			stopGPS(player);
			return;
		}

		// start GPS
		doStartGPS(player, quest, targetPointId, mode);
	}

	private void doStartGPS(Player player, Quest quest, String targetPointId, GPSMode mode) {
		PlayerData data = PlayerData.getPlayerData(player);

		if (player == null || !player.isOnline() || data == null) { // #2485 ?
			return;
		}

		Point point = getPointById(targetPointId);
		if (point != null && (!api.gpsIsActive(player) || !data.getTargetLocation().equals(point.getLocation()))) { // only refresh if needed, otherwise ugly

			QuestCreator.inst().operateSync(() -> {
				if (!player.isOnline() || PlayerData.getPlayerData(player) == null) { // #2485, #2512 ?
					active.remove(player);
					return;
				}

				if (mode.equals(GPSMode.GPS)) {
					ReflectionObject.of(api).invokeVoidMethod("startGPS", "" /* start message */, player, targetPointId); // la vie de ma mère grrrrr
				} else {
					ReflectionObject.of(api).invokeVoidMethod("startCompass", "" /* start message */, player, targetPointId); // la vie de ma mère grrrrr
				}
			});
		}
		active.put(player, Pair.of(quest, targetPointId));
	}

	public void stopGPS(Player player) {
		Pair<Quest, String> pair = active.remove(player);
		if (pair != null) {
			// stop navigation if he has the correct point
			PlayerData data = PlayerData.getPlayerData(player);
			if (data != null && data.isGpsActive() && data.getPath() != null && data.getPath().getCurrentTarget() != null
					&& pair.getB().equals(data.getPath().getCurrentTarget().getName())) {
				QuestCreator.inst().operateSync(() -> {
					api.stopGPS(player); // this will trigger stop event above ; don't care, the pair is no longer in 'active'
				});
			}

			// unregister point
			api.removePoint(pair.getB());
		}
	}

	private Point getPointById(String id) {
		Point point = GPSManager.getInstance().getPointByName(id);
		if (point != null) {
			return point;
		}
		return GPSManager.getInstance().getExternalPoints().computeIfAbsent(QuestCreator.inst(), __ -> new ArrayList<>()).stream()
				.filter(pt -> pt.getName().equals(id)).findFirst().orElse(null);
	}

}
