package com.guillaumevdn.questcreator.integration.boss.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementBossObjectiveList extends ListElement<ElementBossObjective> {

	private boolean allowInitialProgression;
	
	public ElementBossObjectiveList(Element parent, String id, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
		this.allowInitialProgression = allowInitialProgression;
	}

	// ----- element
	@Override
	public ElementBossObjective createElement(String elementId) {
		return new ElementBossObjective(this, elementId, allowInitialProgression, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.ZOMBIE_HEAD;
	}

}
