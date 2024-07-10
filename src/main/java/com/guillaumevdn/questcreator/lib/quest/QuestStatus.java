package com.guillaumevdn.questcreator.lib.quest;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;

/**
 * @author GuillaumeVDN
 */
public enum QuestStatus {

	// ----- this is the order in which the particles will be displayed, and in general it's also the priorities I'll try to
	// keep
	AVAILABLE(CommonMats.GREEN_WOOL), PROGRESS(CommonMats.YELLOW_WOOL), COOLDOWN(CommonMats.ORANGE_WOOL), UNAVAILABLE(CommonMats.BLACK_WOOL),
	COMPLETED(CommonMats.BLUE_WOOL);

	private Mat icon;

	QuestStatus(Mat icon) {
		this.icon = icon;
	}

	public Mat getIcon() {
		return icon;
	}

}
