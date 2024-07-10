package com.guillaumevdn.questcreator.lib.element.container;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementConditionsSwitchElement extends ContainerElement {

	private ElementConditions conditions = add(
			new ElementConditions(this, "conditions", Need.required(), TextEditorQC.descriptionObjectTypeConditionsSwitchElementConditions));
	private ElementGoto goto_ = add(new ElementGoto(this, "goto", Need.required(), TextEditorQC.descriptionObjectTypeLogicSwitchElementGoto));

	public ElementConditionsSwitchElement(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementConditions getConditions() {
		return conditions;
	}

	public ElementGoto getGoto() {
		return goto_;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOK;
	}

}
