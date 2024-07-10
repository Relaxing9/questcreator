package com.guillaumevdn.questcreator.lib.queue;

import org.bukkit.Bukkit;

import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.api.QueueChangePositionEvent;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsCheckResult;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsPreconditions;

/**
 * @author GuillaumeVDN
 */
public final class QueueUtils {

	public static void attemptStart() {
		for (String modelId : WorkerQC.inst().copyQueuedModels()) {
			ElementModel model = ConfigQC.models.getElement(modelId).orNull();
			if (model != null) {
				attemptStart(model);
			}
		}
	}

	public static boolean attemptStart(ElementModel model) {
		// try to start next queue element
		QueuedQuest quest = WorkerQC.inst().getFirstQueuedQuest(model);
		if (quest != null) {
			PreconditionsCheckResult result = QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_MUST_START_FROM_QUEUE, model, quest.getParty());
			if (result.getResult().equals(PreconditionsCheckResult.Result.VALID)) {
				// invalid preconditions : add to end of queue
				boolean start = QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_CAN_START_FROM_QUEUE, model, quest.getParty()).getResult()
						.equals(PreconditionsCheckResult.Result.VALID);
				if (!start) {
					WorkerQC.inst().queueQuest(quest);
					quest.remindPosition(TextQC.messageQueueCouldntStartPosition);
				}
				// valid preconditions : start
				else {
					WorkerQC.inst().dequeueQuest(quest);
					TextQC.messageQueueStarted.replace("{quest}", () -> quest.getModel().getDisplayName().parse(quest).orNull()).send(quest.getParty());
					QuestUtilsFlowStart.doStartQuest(model, quest.getParty(), quest.getStartCause());
				}
				// check the next one (maybe we were put further in the queue because couldn't start, or who knows, maybe multiple
				// queued quests can start for some reason)
				// - also, don't reattempt if we couldn't start (put later in queue) and if there's only one quest in queue
				if ((start || WorkerQC.inst().countQueue(model) > 1) && !attemptStart(model)) {
					// notify places changes if next one couldn't be started (so the message isn't spammed)
					WorkerQC.inst().iterateQueuedQuests(model.getId(), qu -> qu.remindPosition());
					Bukkit.getPluginManager().callEvent(new QueueChangePositionEvent(quest, WorkerQC.inst().getQueuedQuestPosition(quest)));
				}
				return start;
			}
		}
		// nothing
		return false;
	}

}
