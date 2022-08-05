package com.guillaumevdn.questcreator.lib.condition.type.common;

import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.time.in.TimeInDay;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeTimeInDay extends ConditionTypeTimeIn<TimeInDay> {

	public ConditionTypeTimeInDay(String id) {
		super(id);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.addTimeInDay("start", Need.required(), TextEditorQC.descriptionConditionDayTimeStart);
		condition.addTimeInDay("end", Need.required(), TextEditorQC.descriptionConditionDayTimeEnd);
	}

}
