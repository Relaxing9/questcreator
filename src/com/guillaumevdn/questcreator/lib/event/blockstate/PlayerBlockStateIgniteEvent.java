package com.guillaumevdn.questcreator.lib.event.blockstate;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockIgniteEvent;

/**
 * @author GuillaumeVDN
 */
public class PlayerBlockStateIgniteEvent extends Event implements Cancellable {

	private BlockIgniteEvent event;
	private BlockState block;

	public PlayerBlockStateIgniteEvent(BlockIgniteEvent event, Block onFire) {
		super(!Bukkit.isPrimaryThread());
		this.event = event;
		this.block = onFire.getState();
	}

	// ----- get
	public BlockIgniteEvent getEvent() {
		return event;
	}

	public Player getPlayer() {
		return event.getPlayer();
	}

	public BlockState getOnFire() {
		return block;
	}

	// ----- handlers
	private static final HandlerList handlers = new HandlerList();

	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

	// ----- cancellable
	private boolean cancelled = false;

	@Override
	public boolean isCancelled() {
		return cancelled;
	}

	@Override
	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

}
