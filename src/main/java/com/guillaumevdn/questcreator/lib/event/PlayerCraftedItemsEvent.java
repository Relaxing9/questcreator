package com.guillaumevdn.questcreator.lib.event;

import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

/**
 * @author GuillaumeVDN
 */
public class PlayerCraftedItemsEvent extends Event {

	private Player player;
	private Map<Integer, ItemStack> cost, crafted;

	public PlayerCraftedItemsEvent(Player player, Map<Integer, ItemStack> cost, Map<Integer, ItemStack> crafted) {
		super(!Bukkit.isPrimaryThread());
		this.player = player;
		this.cost = cost;
		this.crafted = crafted;
	}

	public Player getPlayer() {
		return player;
	}

	public Map<Integer, ItemStack> getCost() {
		return cost;
	}

	public Map<Integer, ItemStack> getCrafted() {
		return crafted;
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
