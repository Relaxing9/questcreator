package com.guillaumevdn.questcreator.task.data;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;

/**
 * @author GuillaumeVDN
 */
public class InactiveQuestCancelTask implements ThrowableRunnable {

	@Override
	public void run() {
		if (ConfigQC.inactiveQuestCancelMillis > 0L) {
			BoardQuests.inst().iterateCache((__, quest) -> {
				if (quest.getState().isRunning()) {
					if (System.currentTimeMillis() - quest.getLastUpdate() >= ConfigQC.inactiveQuestCancelMillis) {
						TextQC.messageQuestCancelInactive.replace("{quest}", () -> quest.getModel().getDisplayName().parse(quest).orNull())
								.replace("{time}", () -> StringUtils.formatDurationMillis(System.currentTimeMillis() - quest.getLastUpdate()))
								.send(quest.getOnlinePlayers());
						QuestUtilsFlowStop.stopQuest(quest, QuestStopCause.INACTIVE_CANCEL, QuestEndType.CANCEL, null);
					}
				}
			});
		}
	}

}
