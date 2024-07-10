package com.guillaumevdn.questcreator.lib.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.inventory.ItemStack;

/**
 * This is basically EnchantItemEvent but it gives the result as well
 * 
 * @author GuillaumeVDN
 */
public class PlayerItemEnchantEvent extends Event implements Cancellable {

	private EnchantItemEvent event;
	private ItemStack result;

	public PlayerItemEnchantEvent(EnchantItemEvent event) {
		super(!Bukkit.isPrimaryThread());
		this.event = event;
		this.result = event.getItem().clone();
		event.getEnchantsToAdd().forEach((ench, level) -> {
			result.addUnsafeEnchantment(ench, level);
		});
	}

	// ----- get
	public Player getPlayer() {
		return event.getEnchanter();
	}

	public EnchantItemEvent getEvent() {
		return event;
	}

	public ItemStack getOriginal() {
		return event.getItem();
	}

	public ItemStack getResult() {
		return result;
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
	@Override
	public boolean isCancelled() {
		return event.isCancelled();
	}

	@Override
	public void setCancelled(boolean cancelled) {
		event.setCancelled(cancelled);
	}

}
