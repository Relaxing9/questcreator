package com.guillaumevdn.questcreator.lib.event.blockstate;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * @author GuillaumeVDN
 */
public class BlockStateBreakEvent extends Event implements Cancellable {

	private List<BlockState> blockStates;
	private Player player;

	public BlockStateBreakEvent(List<BlockState> blockStates, Player player) {
		super(!Bukkit.isPrimaryThread());
		this.blockStates = blockStates;
		this.player = player;
	}

	// ----- get
	public List<BlockState> getBlocks() {
		return blockStates;
	}

	public Player getPlayer() {
		return player;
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

	// ----- handlers
	private static final HandlerList handlers = new HandlerList();

	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
