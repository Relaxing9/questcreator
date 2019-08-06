package com.guillaumevdn.questcreator.api;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.questcreator.module.model.Branch;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.quest.Quest;

/**
 * Called when a quest object is completed
 */
public class QuestObjectCompleteEvent extends Event {

	// base
	private Quest quest;
	private Branch branch;
	private QObject object;
	private Player player;

	public QuestObjectCompleteEvent(Quest quest, Branch branch, QObject object, Player player, boolean async) {
		super(async);
		this.quest = quest;
		this.branch = branch;
		this.object = object;
		this.player = player;
	}

	// get
	public Quest getQuest() {
		return quest;
	}

	public Branch getBranch() {
		return branch;
	}

	public QObject getObject() {
		return object;
	}

	/**
	 * @return the player who completed the object (can be null)
	 */
	public Player getPlayer() {
		return player;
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
