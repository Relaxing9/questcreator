package com.guillaumevdn.questcreator.api;

import java.util.Collection;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.model.Model;

/**
 * Called when a quest has check the preconditions and start conditions and is ready to be put in a "waiting state" (when the leader can invite players).
 */
public class QuestPreStartEvent extends Event implements Cancellable {

	// base
	private Model model;
	private StartCause cause;
	private Player leader;
	private Collection<Player> coopPlayers;

	public QuestPreStartEvent(Model model, StartCause cause, Player leader, Collection<Player> coopPlayers) {
		this.model = model;
		this.cause = cause;
		this.leader = leader;
		this.coopPlayers = coopPlayers;
	}

	// get
	public Model getModel() {
		return model;
	}

	public void setModel(Model model) {
		this.model = model;
	}

	public StartCause getCause() {
		return cause;
	}

	public Player getLeader() {
		return leader;
	}

	public Collection<Player> getCoopPlayers() {
		return coopPlayers;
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
