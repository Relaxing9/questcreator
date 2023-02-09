package com.guillaumevdn.questcreator.lib.time;

import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementTimeLimit;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementTimeLimitGoto extends ElementTimeLimit {
	
	private ElementGoto failGoto = add(new ElementGoto(this, "fail_goto", Need.optional(), TextEditorQC.descriptionModelTimeLimitFailGoto));

	public ElementTimeLimitGoto(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementGoto getFailGoto() {
		return failGoto;
	}

}
