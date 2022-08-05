package com.guillaumevdn.questcreator.api;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class QuestAppliedGotoEvent extends Event {

	private AbstractQuest quest;
	private Branch fromBranch;
	private Goto goto_;
	private UUID individual;

	public QuestAppliedGotoEvent(AbstractQuest quest, Branch fromBranch, Goto goto_, UUID individual) {
		super(!Bukkit.isPrimaryThread());
		this.quest = quest;
		this.fromBranch = fromBranch;
		this.goto_ = goto_;
		this.individual = individual;
	}

	// ----- get
	public AbstractQuest getQuest() {
		return quest;
	}

	public Branch getFromBranch() {
		return fromBranch;
	}

	public Goto getGoto_() {
		return goto_;
	}

	public UUID getIndividual() {
		return individual;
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
