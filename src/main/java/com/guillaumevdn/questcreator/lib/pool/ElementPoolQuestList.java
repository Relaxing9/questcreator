package com.guillaumevdn.questcreator.lib.pool;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementPoolQuestList extends ListElement<ElementPoolQuest> {

	public ElementPoolQuestList(Element parent, String id, Need need, Text editorDescription) {
		super(false, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	protected ElementPoolQuest createElement(String elementId) {
		return new ElementPoolQuest(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOKSHELF;
	}

}
