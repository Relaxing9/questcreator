package com.guillaumevdn.questcreator.lib.quest.call;

import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class QuestCallBranch extends QuestCall {

	private final Branch branch;

	public QuestCallBranch(AbstractQuest quest, Branch branch) {
		super(QuestCallType.BRANCH, quest);
		this.branch = branch;
	}

	// ----- get
	public final Branch getBranch() {
		return branch;
	}

}
