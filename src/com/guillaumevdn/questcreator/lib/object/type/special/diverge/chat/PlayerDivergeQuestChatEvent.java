package com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class PlayerDivergeQuestChatEvent extends PlayerEvent {

	private AbstractQuest quest;
	private Branch branch;
	private AbstractElementQuestObject object;
	private ElementDivergenceChat divergence;

	public PlayerDivergeQuestChatEvent(Player player, AbstractQuest quest, Branch branch, AbstractElementQuestObject object, ElementDivergenceChat divergence) {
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

	public ElementDivergenceChat getDivergence() {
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
