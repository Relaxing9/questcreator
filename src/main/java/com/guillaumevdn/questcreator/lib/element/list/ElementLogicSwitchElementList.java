package com.guillaumevdn.questcreator.lib.element.list;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.element.container.ElementLogicSwitchElement;

/**
 * @author GuillaumeVDN
 */
public class ElementLogicSwitchElementList extends ListElement<ElementLogicSwitchElement> {

	public ElementLogicSwitchElementList(Element parent, String id, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	public ElementLogicSwitchElement createElement(String elementId) {
		return new ElementLogicSwitchElement(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return values().stream().map(elem -> elem.editorIconType()).filter(elem -> !elem.equals(CommonMats.DIRT)).findFirst().orElse(CommonMats.DIRT);
	}

}
