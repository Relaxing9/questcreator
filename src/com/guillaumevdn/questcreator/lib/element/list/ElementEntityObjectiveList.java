package com.guillaumevdn.questcreator.lib.element.list;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.element.container.ElementEntityObjective;

/**
 * @author GuillaumeVDN
 */
public class ElementEntityObjectiveList extends ListElement<ElementEntityObjective> {

	private boolean allowInitialProgression;
	
	public ElementEntityObjectiveList(Element parent, String id, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
		this.allowInitialProgression = allowInitialProgression;
	}

	// ----- element
	@Override
	public ElementEntityObjective createElement(String elementId) {
		return new ElementEntityObjective(this, elementId, allowInitialProgression, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.GUNPOWDER;
	}

}
