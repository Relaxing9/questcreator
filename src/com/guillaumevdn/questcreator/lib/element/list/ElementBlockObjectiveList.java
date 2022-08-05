package com.guillaumevdn.questcreator.lib.element.list;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.element.container.ElementBlockObjective;

/**
 * @author GuillaumeVDN
 */
public class ElementBlockObjectiveList extends ListElement<ElementBlockObjective> {

	private boolean allowStates;
	private boolean allowInitialProgression;

	public ElementBlockObjectiveList(Element parent, String id, boolean allowStates, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
		this.allowStates = allowStates;
		this.allowInitialProgression = allowInitialProgression;
	}

	// ----- element
	@Override
	public ElementBlockObjective createElement(String elementId) {
		return new ElementBlockObjective(this, elementId, allowStates, allowInitialProgression, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return values().stream().map(elem -> elem.editorIconType()).filter(elem -> !elem.equals(CommonMats.DIRT)).findFirst().orElse(CommonMats.DIRT);
	}

}
