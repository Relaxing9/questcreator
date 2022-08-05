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
public class ElementFunctionalBranchList extends ListElement<ElementFunctionalBranch> {

	public ElementFunctionalBranchList(Element parent, String id, Need need, Text editorDescription) {
		super(false, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	protected ElementFunctionalBranch createElement(String elementId) {
		return new ElementFunctionalBranch(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.REPEATER;
	}

}
