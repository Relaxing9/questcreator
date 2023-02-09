package com.guillaumevdn.questcreator.lib.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * @author GuillaumeVDN
 */
public class PlayerSpawnedEntityEvent extends Event {

	private Player player;
	private Entity entity;

	public PlayerSpawnedEntityEvent(Player player, Entity entity) {
		super(!Bukkit.isPrimaryThread());
		this.player = player;
		this.entity = entity;
	}
	
	public Player getPlayer() {
		return player;
	}

	public Entity getEntity() {
		return entity;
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
