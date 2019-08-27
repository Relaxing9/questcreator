package com.guillaumevdn.questcreator.api;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.quest.Quest;

/**
 * Called when a quest is stopped
 */
public class QuestStopEvent extends Event {

	// base
	private Quest quest;
	private boolean succeed;

	public QuestStopEvent(Quest quest, boolean succeed) {
		this.quest = quest;
		this.succeed = succeed;
	}

	// get
	public Quest getQuest() {
		return quest;
	}

	public StopCause getCause() {
		return quest.getStopCause();
	}

	/**
	 * @return true if the player succeed to the quest
	 */
	public boolean succeed() {
		return succeed;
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
