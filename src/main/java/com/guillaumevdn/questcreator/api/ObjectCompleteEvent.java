package com.guillaumevdn.questcreator.api;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ObjectCompleteEvent extends Event {

	private AbstractQuest quest;
	private Branch branch;
	private AbstractElementQuestObject object;

	public ObjectCompleteEvent(AbstractQuest quest, Branch branch, AbstractElementQuestObject object) {
		super(!Bukkit.isPrimaryThread());
		this.quest = quest;
		this.branch = branch;
		this.object = object;
	}

	// ----- get
	public AbstractQuest getQuest() {
		return quest;
	}

	public Branch getBranch() {
		return branch;
	}

	public AbstractElementQuestObject getObject() {
		return object;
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
