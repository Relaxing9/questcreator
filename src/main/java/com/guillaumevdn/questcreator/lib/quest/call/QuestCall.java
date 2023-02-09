package com.guillaumevdn.questcreator.lib.quest.call;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.string.placeholder.ReplacerData;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class QuestCall implements Replacer {

	private final QuestCallType type;
	private final AbstractQuest quest;
	private final Player leader;

	protected QuestCall(QuestCallType type, AbstractQuest quest) {
		this.type = type;
		this.quest = quest;
		this.leader = quest.getOnlineLeader();
	}

	// ----- get
	public final QuestCallType getType() {
		return type;
	}

	public final AbstractQuest getQuest() {
		return quest;
	}

	@Override
	public ReplacerData getReplacerData() {
		return quest.getReplacerData();
	}

	public final Player getLeader() {
		return leader;
	}

	// ----- type
	public static enum QuestCallType {
		BRANCH, PROGRESS_EVENT, PROGRESS_TIMER
	}

}
