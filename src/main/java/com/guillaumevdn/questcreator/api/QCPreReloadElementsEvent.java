package com.guillaumevdn.questcreator.api;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * @author GuillaumeVDN
 */
public class QCPreReloadElementsEvent extends Event {

	public QCPreReloadElementsEvent() {
		super(!Bukkit.isPrimaryThread());
	}

	// ----- handlers
	private static final HandlerList handlers = new HandlerList();

	@Override
	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
