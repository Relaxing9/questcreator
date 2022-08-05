package com.guillaumevdn.questcreator.task.data;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;

/**
 * @author GuillaumeVDN
 */
public class LocalBoardCleanEntitiesTask implements ThrowableRunnable {

	@Override
	public void run() {
		BoardQuests.inst().iterateCache((__, quest) -> quest.cleanLinkedMobs());
		BoardLocalQC.inst().cleanEntities();
	}

}
