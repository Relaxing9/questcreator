package com.guillaumevdn.questcreator.integration.dreamfish.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementDreamFishObjectiveList extends ListElement<ElementDreamFishObjective> {

	private boolean allowInitialProgression;
	
	public ElementDreamFishObjectiveList(Element parent, String id, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
		this.allowInitialProgression = allowInitialProgression;
	}

	// ----- element
	@Override
	public ElementDreamFishObjective createElement(String elementId) {
		return new ElementDreamFishObjective(this, elementId, allowInitialProgression, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.FISHING_ROD;
	}

}
