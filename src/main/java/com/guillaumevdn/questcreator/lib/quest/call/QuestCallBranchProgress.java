package com.guillaumevdn.questcreator.lib.quest.call;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class QuestCallBranchProgress extends QuestCallProgress {

	private final Branch branch;

	public QuestCallBranchProgress(AbstractQuest quest, Branch branch, long timerTicks, long elapsedTicks) {
		super(quest, timerTicks, elapsedTicks);
		this.branch = branch;
	}

	public QuestCallBranchProgress(AbstractQuest quest, Branch branch, Event event, QuestObjectEvent objectEvent, Player eventPlayer) {
		super(quest, event, objectEvent, eventPlayer);
		this.branch = branch;
	}

	// ----- get
	public Branch getBranch() {
		return branch;
	}

}
