package com.guillaumevdn.questcreator.api;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class QuestStartEvent extends Event {

	private AbstractQuest quest;

	public QuestStartEvent(AbstractQuest quest) {
		super(!Bukkit.isPrimaryThread());
		this.quest = quest;
	}

	// ----- get
	public AbstractQuest getQuest() {
		return quest;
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
