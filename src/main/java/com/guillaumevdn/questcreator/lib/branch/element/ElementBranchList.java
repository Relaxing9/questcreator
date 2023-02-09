package com.guillaumevdn.questcreator.lib.branch.element;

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
public class ElementBranchList extends ReferenceableListElement<ElementBranch> {

	public ElementBranchList(Element parent, String id, Need need, Text editorDescription) {
		super(ConfigQC.globalBranches, false, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	protected ElementBranch createLocalElement(String elementId) {
		ElementBranch branch = new ElementBranch(this, elementId, Need.optional(), null);
		branch.getType(); // this will give it the default type and fill its parameters
		return branch;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.REPEATER;
	}

}
