package com.guillaumevdn.questcreator.integration.gps;

import java.util.Collection;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.QuestCreator;
import com.live.bemmamin.gps.api.GPSAPI;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class GPSIntegration extends PluginIntegration {

	// base
	private GPSAPI gps = null;

	public GPSIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// get API instance
		this.gps = new GPSAPI(QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationGPS(this);
	}

	@Override
	public void disable() {
		// remove GPS points
		gps.removeAllPoints();
		// unregister
		QuestCreator.inst().setIntegrationGPS(null);
	}

	public void setTarget(Collection<Player> players, Location location) {
		for (Player player : players) {
			setTarget(player, location);
		}
	}

	public void setTarget(Player player, Location location) {
		gps.startCompass(player, location);
	}

	public void stop(Collection<Player> players) {
		for (Player player : players) {
			stop(player);
		}
	}

	public void stop(Player player) {
		if (isActive(player)) {
			gps.stopGPS(player);
		}
	}

	public boolean isActive(Collection<Player> players) {
		for (Player player : players) {
			if (!isActive(player)) {
				return false;
			}
		}
		return true;
	}

	public boolean isActive(Player player) {
		return gps.gpsIsActive(player);
	}

}
