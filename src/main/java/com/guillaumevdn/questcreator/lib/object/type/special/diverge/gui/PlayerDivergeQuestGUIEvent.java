package com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class PlayerDivergeQuestGUIEvent extends PlayerEvent {

	private AbstractQuest quest;
	private Branch branch;
	private AbstractElementQuestObject object;
	private ElementDivergenceGUI divergence;

	public PlayerDivergeQuestGUIEvent(Player player, AbstractQuest quest, Branch branch, AbstractElementQuestObject object, ElementDivergenceGUI divergence) {
		super(player);
		this.quest = quest;
		this.branch = branch;
		this.object = object;
		this.divergence = divergence;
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

	public ElementDivergenceGUI getDivergence() {
		return divergence;
	}

	// ----- handlers
	private static final HandlerList handlers = new HandlerList();

	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
