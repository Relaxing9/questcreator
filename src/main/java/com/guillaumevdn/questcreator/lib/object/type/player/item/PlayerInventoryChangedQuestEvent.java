package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

/**
 * This will trigger once when the plugin is reload/when the player connects
 * 
 * @author GuillaumeVDN
 */
public class PlayerInventoryChangedQuestEvent extends Event {

	private Player player;
	private Map<Integer, ItemStack> removed, added;

	public PlayerInventoryChangedQuestEvent(Player player, Map<Integer, ItemStack> removed, Map<Integer, ItemStack> added) {
		super(!Bukkit.isPrimaryThread());
		this.player = player;
		this.removed = removed;
		this.added = added;
	}

	// ----- get
	public Player getPlayer() {
		return player;
	}

	public Map<Integer, ItemStack> getRemoved() {
		return removed;
	}

	public Map<Integer, ItemStack> getAdded() {
		return added;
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
