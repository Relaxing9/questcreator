package com.guillaumevdn.questcreator.lib.activator.type;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorType;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;

/**
 * @author GuillaumeVDN
 */
public final class ActivatorTypeAuto extends ActivatorType {

	public ActivatorTypeAuto(String id) {
		super(id, CommonMats.GREEN_WOOL);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementActivator activator) {
		super.doFillTypeSpecificElements(activator);
		activator.addDuration("delay", Need.required(), null, null, TextEditorQC.descriptionActivatorAutoDelay);
	}

}
