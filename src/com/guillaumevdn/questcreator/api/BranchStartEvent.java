package com.guillaumevdn.questcreator.api;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class BranchStartEvent extends Event {

	private AbstractQuest quest;
	private Branch branch;

	public BranchStartEvent(AbstractQuest quest, Branch branch) {
		super(!Bukkit.isPrimaryThread());
		this.quest = quest;
		this.branch = branch;
	}

	// ----- get
	public AbstractQuest getQuest() {
		return quest;
	}

	public Branch getBranch() {
		return branch;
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
