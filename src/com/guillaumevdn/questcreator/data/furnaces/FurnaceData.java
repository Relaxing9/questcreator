package com.guillaumevdn.questcreator.data.furnaces;

import java.util.UUID;

import com.guillaumevdn.gcore.lib.gui.InventoryState;

public class FurnaceData {

	private UUID player;
	private InventoryState currentState;

	public FurnaceData(UUID player, InventoryState currentState) {
		this.player = player;
		this.currentState = currentState;
	}

	public UUID getPlayer() {
		return player;
	}

	public InventoryState getCurrentState() {
		return currentState;
	}

}
