package com.guillaumevdn.questcreator.lib.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * @author GuillaumeVDN
 */
public class TurtlesBreedEvent extends Event {

	private Entity parent1;
	private Entity parent2;
	private Player breeder;

	public TurtlesBreedEvent(Entity parent1, Entity parent2, Player breeder) {
		super(!Bukkit.isPrimaryThread());
		this.parent1 = parent1;
		this.parent2 = parent2;
		this.breeder = breeder;
	}

	public Entity getParent1() {
		return parent1;
	}

	public Entity getParent2() {
		return parent2;
	}

	public Player getBreeder() {
		return breeder;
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
