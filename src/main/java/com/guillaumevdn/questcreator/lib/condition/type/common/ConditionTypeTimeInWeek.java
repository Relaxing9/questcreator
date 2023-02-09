package com.guillaumevdn.questcreator.lib.condition.type.common;

import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.time.in.TimeInWeek;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeTimeInWeek extends ConditionTypeTimeIn<TimeInWeek> {

	public ConditionTypeTimeInWeek(String id) {
		super(id);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.addTimeInWeek("start", Need.required(), TextEditorQC.descriptionConditionWeekTimeStart);
		condition.addTimeInWeek("end", Need.required(), TextEditorQC.descriptionConditionWeekTimeEnd);
	}

}
