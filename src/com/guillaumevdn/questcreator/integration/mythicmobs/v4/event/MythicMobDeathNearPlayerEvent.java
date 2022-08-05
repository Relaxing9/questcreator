package com.guillaumevdn.questcreator.integration.mythicmobs.v4.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicMobDeathEvent;

/**
 * @author GuillaumeVDN
 */
public class MythicMobDeathNearPlayerEvent extends Event {

	private MythicMobDeathEvent event;
	private Player player;
	private double distance;

	public MythicMobDeathNearPlayerEvent(MythicMobDeathEvent event, Player player, double distance) {
		this.event = event;
		this.player = player;
		this.distance = distance;
	}

	// ----- -----

	public MythicMobDeathEvent getDeathEvent() {
		return event;
	}

	public Player getPlayer() {
		return player;
	}

	public double getDistance() {
		return distance;
	}

	// ----- handlers

	private static final HandlerList handlers = new HandlerList();

	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
