package com.guillaumevdn.questcreator.lib.event;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDeathEvent;

/**
 * @author GuillaumeVDN
 */
public class EntityDeathNearPlayerEvent extends Event {

	private EntityDeathEvent event;
	private Player player;
	private double distance;

	public EntityDeathNearPlayerEvent(EntityDeathEvent event, Player player, double distance) {
		this.event = event;
		this.player = player;
		this.distance = distance;
	}

	public EntityDeathEvent getDeathEvent() {
		return event;
	}

	public Player getPlayer() {
		return player;
	}

	public Entity getEntity() {
		return event.getEntity();
	}

	public double getDistance() {
		return distance;
	}

	private static final HandlerList handlers = new HandlerList();

	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
