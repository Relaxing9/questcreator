package com.guillaumevdn.questcreator.lib.event.blockstate;

import org.bukkit.Bukkit;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

/**
 * @author GuillaumeVDN
 */
public class BlockStatePlaceEvent extends Event implements Cancellable {

	private final Cancellable event;
	private final Player player;
	private final BlockState replacedBlockState;
	private final BlockState blockState;
	private final ItemStack itemInHand;

	public BlockStatePlaceEvent(BlockPlaceEvent event) {
		this(event, event.getPlayer(), event.getBlockReplacedState(), event.getBlock().getState(), event.getItemInHand());
	}

	public BlockStatePlaceEvent(Cancellable event, Player player, BlockState replacedBlockState, BlockState blockState, ItemStack itemInHand) {
		super(!Bukkit.isPrimaryThread());
		this.event = event;
		this.player = player;
		this.replacedBlockState = replacedBlockState;
		this.blockState = blockState;
		this.itemInHand = itemInHand;
	}

	// ----- get
	public Player getPlayer() {
		return player;
	}

	public BlockState getBlock() {
		return blockState;
	}

	public BlockState getReplacedBlock() {
		return replacedBlockState;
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
