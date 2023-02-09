package com.guillaumevdn.questcreator.lib.condition.type.common;

import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.time.in.TimeInYear;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeTimeInYear extends ConditionTypeTimeIn<TimeInYear> {

	public ConditionTypeTimeInYear(String id) {
		super(id);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.addTimeInYear("start", Need.required(), TextEditorQC.descriptionConditionYearTimeStart);
		condition.addTimeInYear("end", Need.required(), TextEditorQC.descriptionConditionYearTimeEnd);
	}

}
