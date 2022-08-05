package com.guillaumevdn.questcreator.lib.activator;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementType;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;

/**
 * @author GuillaumeVDN
 */
public abstract class ActivatorType extends TypableElementType<ElementActivator> {

	public ActivatorType(String id, Mat icon) {
		super(id, icon);
	}

}
