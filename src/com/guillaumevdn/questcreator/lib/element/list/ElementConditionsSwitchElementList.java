package com.guillaumevdn.questcreator.lib.element.list;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.element.container.ElementConditionsSwitchElement;

/**
 * @author GuillaumeVDN
 */
public class ElementConditionsSwitchElementList extends ListElement<ElementConditionsSwitchElement> {

	public ElementConditionsSwitchElementList(Element parent, String id, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	public ElementConditionsSwitchElement createElement(String elementId) {
		return new ElementConditionsSwitchElement(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return values().stream().map(elem -> elem.editorIconType()).filter(elem -> !elem.equals(CommonMats.DIRT)).findFirst().orElse(CommonMats.DIRT);
	}

}
