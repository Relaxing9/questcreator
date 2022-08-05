package com.guillaumevdn.questcreator.lib.element.container;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementLogicSwitchElement extends ContainerElement {

	private ElementString logic = addString("logic", Need.required(), ConditionTypeLogic.buildLogicDescription());
	private ElementGoto goto_ = add(new ElementGoto(this, "goto", Need.required(), TextEditorQC.descriptionObjectTypeLogicSwitchElementGoto));

	public ElementLogicSwitchElement(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementString getLogic() {
		return logic;
	}

	public ElementGoto getGoto() {
		return goto_;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOK;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> desc = new ArrayList<>();
		logic.parseGeneric().ifPresentDo(logic -> desc.add(logic));
		goto_.parseGeneric().ifPresentDo(goto_ -> desc.add("goto " + goto_.getType().name() + " " + StringUtils.toTextString(" ", goto_.getArguments())));
		return desc.isEmpty() ? null : desc;
	}

}
