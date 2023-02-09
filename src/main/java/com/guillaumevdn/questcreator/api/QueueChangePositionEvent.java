package com.guillaumevdn.questcreator.api;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.questcreator.lib.queue.QueuedQuest;

/**
 * @author GuillaumeVDN
 */
public class QueueChangePositionEvent extends Event {

	private QueuedQuest quest;
	private int position;

	public QueueChangePositionEvent(QueuedQuest quest, int position) {
		super(!Bukkit.isPrimaryThread());
		this.quest = quest;
		this.position = position;
	}

	// ----- get
	public QueuedQuest getQuest() {
		return quest;
	}

	public int getPosition() {
		return position;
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
