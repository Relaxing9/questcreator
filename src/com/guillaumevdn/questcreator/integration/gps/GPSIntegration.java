package com.guillaumevdn.questcreator.integration.gps;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.live.bemmamin.gps.api.GPSAPI;

public class GPSIntegration extends PluginIntegration {

	// base
	private GPSAPI api = null;
	private Map<Quest, Location> targets = new HashMap<Quest, Location>();

	public GPSIntegration(String pluginName) {
		super(pluginName);
	}

	// get
	public GPSAPI getAPI() {
		return api;
	}

	public Map<Quest, Location> getTargets() {
		return targets;
	}

	// methods
	@Override
	public void enable() {
		// get API instance
		this.api = new GPSAPI(QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationGPS(this);
	}

	@Override
	public void disable() {
		// stop GPS
		for (Quest quest : targets.keySet()) {
			stopGPS(quest);
		}
		// remove GPS points
		api.removeAllPoints();
		// unregister
		QuestCreator.inst().setIntegrationGPS(null);
	}

	// methods : GPS
	public void stopGPS(Quest quest) {
		// stop GPS
		for (Player player : UserInfo.getOnlinePlayers(quest.getUsers())) {
			try {
				api.stopGPS(player);
			} catch (Throwable exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Couldn't stop GPS for player " + player.getName() + " in quest " + quest.getModelId() + " (leader " + quest.getLeader().toStringName() + ")");
			}
		}
		// remove points
		targets.remove(quest);
		api.removePoint("questcreator_quest_target_" + quest.getUniqueId().toString());
	}

	public void ensureHasGPS(Quest quest, Location target) {
		// not the same, start
		Location current = targets.get(quest);
		if (current == null || !Utils.coordsEquals(target, current)) {
			startGPS(quest, target);
		}
	}

	private void startGPS(Quest quest, Location target) {
		// stop first
		stopGPS(quest);
		// add point
		String pointId = "questcreator_quest_target_" + quest.getUniqueId().toString();
		api.addPoint(pointId, target.clone());
		targets.put(quest, target);
		// start GPS
		for (Player player : UserInfo.getOnlinePlayers(quest.getUsers())) {
			try {
				api.startCompass("", player, pointId);
			} catch (Throwable exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Couldn't start GPS for player " + player.getName() + " in quest " + quest.getModelId() + " (leader " + quest.getLeader().toStringName() + ")");
			}
		}
	}

}
