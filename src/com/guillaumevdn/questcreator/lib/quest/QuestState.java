package com.guillaumevdn.questcreator.lib.quest;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;

/**
 * @author GuillaumeVDN
 */
public enum QuestState {

	RUNNING(CommonMats.GREEN_WOOL),
	PAUSED(CommonMats.ORANGE_WOOL),
	ENDED(CommonMats.RED_WOOL);

	private Mat icon;

	private QuestState(Mat icon) {
		this.icon = icon;
	}

	// ----- get
	public boolean isRunning() {
		return equals(RUNNING);
	}

	public Mat getIcon() {
		return icon;
	}

}
