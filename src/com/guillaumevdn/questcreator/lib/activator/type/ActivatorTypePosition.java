package com.guillaumevdn.questcreator.lib.activator.type;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.time.TimeUnit;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorType;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;

/**
 * @author GuillaumeVDN
 */
public final class ActivatorTypePosition extends ActivatorType {

	public ActivatorTypePosition(String id) {
		super(id, CommonMats.MINECART);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementActivator activator) {
		super.doFillTypeSpecificElements(activator);
		activator.addPosition("position", Need.required(), TextEditorQC.descriptionActivatorPosition);
		activator.addDuration("delay", Need.required(), 15, TimeUnit.SECOND, TextEditorQC.descriptionActivatorPositionDelay);
	}

}
