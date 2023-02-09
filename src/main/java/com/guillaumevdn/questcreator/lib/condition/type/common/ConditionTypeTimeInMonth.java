package com.guillaumevdn.questcreator.lib.condition.type.common;

import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.time.in.TimeInMonth;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeTimeInMonth extends ConditionTypeTimeIn<TimeInMonth> {

	public ConditionTypeTimeInMonth(String id) {
		super(id);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.addTimeInMonth("start", Need.required(), TextEditorQC.descriptionConditionMonthTimeStart);
		condition.addTimeInMonth("end", Need.required(), TextEditorQC.descriptionConditionMonthTimeEnd);
	}

}
