package com.guillaumevdn.questcreator.lib.event.blockstate;

import org.bukkit.Bukkit;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

/**
 * @author GuillaumeVDN
 */
public class BlockStateInteractEvent extends Event implements Cancellable {

	private PlayerInteractEvent event;
	private BlockState blockState;
	private final ItemStack itemInHand;

	public BlockStateInteractEvent(PlayerInteractEvent event) {
		super(!Bukkit.isPrimaryThread());
		this.event = event;
		this.blockState = event.getClickedBlock() == null ? null : event.getClickedBlock().getState();
		this.itemInHand = event.getItem();
	}

	// ----- get
	public PlayerInteractEvent getEvent() {
		return event;
	}

	public BlockState getBlock() {
		return blockState;
	}

	public Player getPlayer() {
		return event.getPlayer();
	}

	public ItemStack getItemInHand() {
		return itemInHand;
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
