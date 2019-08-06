package com.guillaumevdn.questcreator.api;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import com.guillaumevdn.questcreator.module.object.Divergence;
import com.guillaumevdn.questcreator.module.object.type.ObjectDiverge;
import com.guillaumevdn.questcreator.module.quest.Quest;

/**
 * Called when the leader of the quest makes a choice for a DIVERGE object - this event is used by the plugin itself to detect choices.
 */
public class QuestDivergeEvent extends PlayerEvent {

	// base
	private Quest quest;
	private ObjectDiverge object;
	private Divergence choice;

	public QuestDivergeEvent(Quest quest, ObjectDiverge object, Divergence choice, Player player) {
		super(player);
		this.quest = quest;
		this.object = object;
		this.choice = choice;
	}

	// get
	public Quest getQuest() {
		return quest;
	}

	public ObjectDiverge getObject() {
		return object;
	}

	public Divergence getChoice() {
		return choice;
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
