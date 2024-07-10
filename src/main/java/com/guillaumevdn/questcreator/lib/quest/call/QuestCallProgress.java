package com.guillaumevdn.questcreator.lib.quest.call;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class QuestCallProgress extends QuestCall {

	private final Event event;
	private final QuestObjectEvent objectEvent;
	private final Player eventPlayer;
	private final Long timerTicks;
	private final Long elapsedTicks;

	private QuestCallProgress(QuestCallType type, AbstractQuest quest, Event event, QuestObjectEvent objectEvent, Player eventPlayer, Long timerTicks,
			Long elapsedTicks) {
		super(type, quest);
		this.event = event;
		this.objectEvent = objectEvent;
		this.eventPlayer = eventPlayer;
		this.timerTicks = timerTicks;
		this.elapsedTicks = elapsedTicks;
	}

	public QuestCallProgress(AbstractQuest quest, long timerTicks, long elapsedTicks) {
		this(QuestCallType.PROGRESS_TIMER, quest, null, null, null, timerTicks, elapsedTicks);
	}

	public QuestCallProgress(AbstractQuest quest, Event event, QuestObjectEvent objectEvent, Player eventPlayer) {
		this(QuestCallType.PROGRESS_EVENT, quest, event, objectEvent, eventPlayer, null, null);
	}

	// ----- get
	public final Event getEvent() {
		return event;
	}

	public final QuestObjectEvent getObjectEvent() {
		return objectEvent;
	}

	public final Player getEventPlayer() {
		return eventPlayer;
	}

	public final Long getTimerTicks() {
		return timerTicks;
	}

	public final Long getElapsedTicks() {
		return elapsedTicks;
	}

	// ----- clone
	public QuestCallBranchProgress cloneWithBranch(Branch branch) {
		return getType().equals(QuestCallType.PROGRESS_EVENT) ? new QuestCallBranchProgress(getQuest(), branch, getEvent(), getObjectEvent(), getEventPlayer())
				: new QuestCallBranchProgress(getQuest(), branch, getTimerTicks(), getElapsedTicks());
	}

}
