package com.guillaumevdn.questcreator.task.data;

import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.questcreator.lib.gui.RankingGUIInstance;

/**
 * @author GuillaumeVDN
 */
public class RankingGUIRefresh implements ThrowableRunnable {

	@Override
	public void run() {
		RankingGUIInstance.refreshAll();
	}

}
