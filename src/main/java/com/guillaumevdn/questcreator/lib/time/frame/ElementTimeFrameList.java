package com.guillaumevdn.questcreator.lib.time.frame;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ReferenceableListElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.time.frame.ElementTimeFrame;
import com.guillaumevdn.questcreator.ConfigQC;

/**
 * @author GuillaumeVDN
 */
public class ElementTimeFrameList extends ReferenceableListElement<ElementTimeFrame> {

	public ElementTimeFrameList(Element parent, String id, Need need, Text editorDescription) {
		super(ConfigQC.globalTimeFrames, true, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	protected ElementTimeFrame createLocalElement(String elementId) {
		return new ElementTimeFrame(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.CLOCK;
	}

}
