package com.guillaumevdn.questcreator.lib.goto_;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.type.basic.LinearObjectType;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public enum GotoType implements LinearObjectType {

	OBJECT(true, CommonMats.HOPPER, null),
	BRANCH(true, CommonMats.REPEATER, null),
	QUEST_SUCCESS(false, CommonMats.GREEN_WOOL, QuestEndType.SUCCESS),
	QUEST_SUCCESS_THEN_START(true, CommonMats.GREEN_WOOL,  QuestEndType.SUCCESS),
	QUEST_SUCCESS_THEN_START_BYPASS(true, CommonMats.GREEN_WOOL,  QuestEndType.SUCCESS),
	QUEST_FAIL(false, CommonMats.RED_WOOL, QuestEndType.FAIL),
	QUEST_FAIL_THEN_START(true, CommonMats.RED_WOOL, QuestEndType.FAIL),
	QUEST_FAIL_THEN_START_BYPASS(true, CommonMats.RED_WOOL, QuestEndType.FAIL),
	QUEST_CANCEL(false, CommonMats.BLACK_WOOL, QuestEndType.CANCEL),
	QUEST_CANCEL_THEN_START(true, CommonMats.BLACK_WOOL, QuestEndType.CANCEL),
	QUEST_CANCEL_THEN_START_BYPASS(true, CommonMats.BLACK_WOOL, QuestEndType.CANCEL),
	QUEST_COOP_LEAVE(false, CommonMats.BLACK_WOOL, null),
	QUEST_COOP_LEAVE_OR_STOP(false, CommonMats.BLACK_WOOL, QuestEndType.CANCEL),
	NONE(false, CommonMats.BEDROCK, null)
	;

	private boolean requiredParam;
	private Mat icon;
	private QuestEndType questEndType;

	GotoType(boolean requiredParam, Mat icon, QuestEndType questEndType) {
		this.requiredParam = requiredParam;
		this.icon = icon;
		this.questEndType = questEndType;
	}

	// ----- get
	@Override
	public boolean requireParam() {
		return requiredParam;
	}

	public Mat getIcon() {
		return icon;
	}

	public QuestEndType getQuestEndType() {
		return questEndType;
	}

	public boolean isQuestEnd() {
		return questEndType != null;
	}

}
