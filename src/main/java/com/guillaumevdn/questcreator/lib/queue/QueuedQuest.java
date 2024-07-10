package com.guillaumevdn.questcreator.lib.queue;

import java.util.Objects;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.string.placeholder.ReplacerData;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;

/**
 * @author GuillaumeVDN
 */
public class QueuedQuest implements Replacer {

	private ElementModel model;
	private Party party;
	private QuestStartCause startCause;
	private int failCount;

	public QueuedQuest(ElementModel model, Party party, QuestStartCause startCause, int failCount) {
		this.model = model;
		this.party = party;
		this.startCause = startCause;
		this.failCount = failCount;
	}

	// ----- get
	public ElementModel getModel() {
		return model;
	}

	public String getModelId() {
		return model.getId();
	}

	public Party getParty() {
		return party;
	}

	@Override
	public ReplacerData getReplacerData() {
		return party.getReplacerData();
	}

	public Player getReplacer() {
		return party.getLeader();
	}

	public QuestStartCause getStartCause() {
		return startCause;
	}

	public int getFailCount() {
		return failCount;
	}

	// ----- set
	public void setFailCount(int failCount) {
		this.failCount = failCount;
	}

	// ----- do
	public void remindPosition() {
		remindPosition(TextQC.messageQueuePosition);
	}

	public void remindPosition(Text text) {
		int position = WorkerQC.inst().getQueuedQuestPosition(this);
		int max = WorkerQC.inst().getQueuedQuestSize(model.getId());
		text.replace("{quest}", () -> model.getDisplayName().parse(this)).replace("{position}", () -> position).replace("{max}", () -> max)
				.send(party.getAllPlayers());
		party.getAllPlayers().forEach(pl -> LogUtils.log(LogType.USER_QUEST_QUEUE_POSITION, pl, model, position, max));
	}

	// ----- methods
	@Override
	public int hashCode() {
		return Objects.hash(model, party);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		QueuedQuest other = ObjectUtils.castOrNull(obj, QueuedQuest.class);
		return other != null && model.equals(other.model) && Objects.deepEquals(party, other.party);
	}

}
