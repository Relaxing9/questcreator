package com.guillaumevdn.questcreator.lib.element.list;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.element.container.ElementItemObjective;

/**
 * @author GuillaumeVDN
 */
public class ElementItemObjectiveList extends ListElement<ElementItemObjective> {

	private boolean allowInitialProgression;
	private boolean allowMultipleItems;

	public ElementItemObjectiveList(Element parent, String id, boolean allowInitialProgression, boolean allowMultipleItems, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
		this.allowInitialProgression = allowInitialProgression;
		this.allowMultipleItems = allowMultipleItems;
	}

	// ----- element
	@Override
	public ElementItemObjective createElement(String elementId) {
		return new ElementItemObjective(this, elementId, allowInitialProgression, allowMultipleItems, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.APPLE;
	}

}
