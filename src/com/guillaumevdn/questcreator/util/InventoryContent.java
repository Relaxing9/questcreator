package com.guillaumevdn.questcreator.util;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class InventoryContent {

	// base
	private Map<Integer, ItemStack> items = new HashMap<Integer, ItemStack>();
	private ItemStack cursor = null;
	private long lastValidated = 0L;

	// get
	public Map<Integer, ItemStack> getItems() {
		return items;
	}

	public ItemStack getCursor() {
		return cursor;
	}
	
	public long getLastValidated() {
		return lastValidated;
	}
	
	// set
	public void setLastValidated(long lastValidated) {
		this.lastValidated = lastValidated;
	}

	// methods
	public void save(Player player) {
		cursor = player.getItemOnCursor() != null ? player.getItemOnCursor().clone() : null;
		for (int slot = 0; slot < player.getInventory().getContents().length; ++slot) {
			ItemStack item = player.getInventory().getContents()[slot];
			if (item != null) {
				items.put(slot, item.clone());
			}
		}
	}

}