package com.guillaumevdn.questcreator.lib.quest;

import java.util.Set;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;

/**
 * @author GuillaumeVDN
 */
public enum QuestEndType {

	SUCCESS(CommonMats.GREEN_WOOL),
	FAIL(CommonMats.RED_WOOL),
	CANCEL(CommonMats.BLACK_WOOL),
	COOP_LEAVE(CommonMats.BLACK_WOOL)
	;

	private Mat icon;

	QuestEndType(Mat icon) {
		this.icon = icon;
	}

	public Mat getIcon() {
		return icon;
	}

	public static Set<QuestEndType> all() {
		return CollectionUtils.asSet(values());
	}

}
