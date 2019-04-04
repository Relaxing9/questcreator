package be.guillaumevdn.questcreator.api;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.model.Branch;

/**
 * Called when a quest branch is ended
 */
public class QuestBranchCompleteEvent extends Event {

	// base
	private Quest quest;
	private Branch branch;

	public QuestBranchCompleteEvent(Quest quest, Branch branch) {
		this.quest = quest;
		this.branch = branch;
	}

	// get
	public Quest getQuest() {
		return quest;
	}

	public Branch getBranch() {
		return branch;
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
