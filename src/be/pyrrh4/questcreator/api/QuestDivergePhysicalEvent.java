package be.pyrrh4.questcreator.api;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.object.QObject;
import be.pyrrh4.questcreator.module.object.type.ObjectDivergePhysical;

/**
 * Called when the quest diverges due to a physical object completed - object 'DIVERGE_PHYSICAL'.
 */
public class QuestDivergePhysicalEvent extends PlayerEvent {

	// base
	private Quest quest;
	private ObjectDivergePhysical object;
	private QObject choice;

	public QuestDivergePhysicalEvent(Quest quest, ObjectDivergePhysical object, QObject choice, Player player) {
		super(player);
		this.quest = quest;
		this.object = object;
		this.choice = choice;
	}

	// get
	public Quest getQuest() {
		return quest;
	}

	public ObjectDivergePhysical getObject() {
		return object;
	}

	public QObject getChoice() {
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
