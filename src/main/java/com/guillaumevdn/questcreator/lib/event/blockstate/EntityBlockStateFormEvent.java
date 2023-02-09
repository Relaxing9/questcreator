package com.guillaumevdn.questcreator.lib.event.blockstate;

import org.bukkit.Bukkit;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.EntityBlockFormEvent;

/**
 * @author GuillaumeVDN
 */
public class EntityBlockStateFormEvent extends Event implements Cancellable {

	private EntityBlockFormEvent event;
	private BlockState blockState;

	public EntityBlockStateFormEvent(EntityBlockFormEvent event) {
		super(!Bukkit.isPrimaryThread());
		this.event = event;
		this.blockState = event.getBlock().getState();
	}

	// ----- get
	public EntityBlockFormEvent getEvent() {
		return event;
	}

	public BlockState getBlock() {
		return blockState;
	}

	public Entity getEntity() {
		return event.getEntity();
	}

	// ----- cancellable
	@Override
	public boolean isCancelled() {
		return event.isCancelled();
	}

	@Override
	public void setCancelled(boolean cancelled) {
		event.setCancelled(cancelled);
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
