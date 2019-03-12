package be.pyrrh4.questcreator.api;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.model.Branch;
import be.pyrrh4.questcreator.module.object.QObject;

/**
 * Called when a quest object is completed
 */
public class QuestObjectCompleteEvent extends Event {

	// base
	private Quest quest;
	private Branch branch;
	private QObject object;

	public QuestObjectCompleteEvent(Quest quest, Branch branch, QObject object) {
		this.quest = quest;
		this.branch = branch;
		this.object = object;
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

	// handlers
	private static final HandlerList handlers = new HandlerList();

	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
