package com.guillaumevdn.questcreator.lib.functional;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementFunctionalQuestObjectList extends ListElement<ElementFunctionalQuestObject> {

	public ElementFunctionalQuestObjectList(Element parent, String id, Need need, Text editorDescription) {
		super(false, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	protected ElementFunctionalQuestObject createElement(String elementId) {
		return new ElementFunctionalQuestObject(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.HOPPER;
	}

}
