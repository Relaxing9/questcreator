package com.guillaumevdn.questcreator.api;

import java.util.Collection;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.model.Model;

/**
 * Called when a quest is ready to start
 */
public class QuestStartEvent extends Event implements Cancellable {

	// base
	private Model model;
	private StartCause cause;
	private Player leader;
	private Collection<Player> allPlayers;

	public QuestStartEvent(Model model, StartCause cause, Player leader, Collection<Player> allPlayers) {
		this.model = model;
		this.cause = cause;
		this.leader = leader;
		this.allPlayers = allPlayers;
	}

	// get
	public Model getModel() {
		return model;
	}

	public StartCause getCause() {
		return cause;
	}

	public Player getLeader() {
		return leader;
	}

	public Collection<Player> getCoopPlayers() {
		List<Player> all = Utils.asList(allPlayers);
		all.remove(leader);
		return all;
	}

	public Collection<Player> getAllPlayers() {
		return allPlayers;
	}

	// cancellable
	private boolean cancelled = false;

	@Override
	public boolean isCancelled() {
		return cancelled;
	}

	@Override
	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

	// handlers
	private static final HandlerList handlers = new HandlerList();

	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
