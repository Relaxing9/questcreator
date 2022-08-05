package com.guillaumevdn.questcreator.lib.condition.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ReferenceableListElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;

/**
 * @author GuillaumeVDN
 */
public class ElementConditionList extends ReferenceableListElement<ElementCondition> {

	public ElementConditionList(Element parent, String id, Need need, Text editorDescription) {
		super(ConfigQC.globalConditions, true, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	protected ElementCondition createLocalElement(String elementId) {
		return new ElementCondition(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.REPEATER;
	}

}
