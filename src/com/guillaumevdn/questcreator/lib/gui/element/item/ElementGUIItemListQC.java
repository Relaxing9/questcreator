package com.guillaumevdn.questcreator.lib.gui.element.item;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ReferenceableListElement;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;

/**
 * @author GuillaumeVDN
 */
public class ElementGUIItemListQC extends ReferenceableListElement<ElementGUIItem> {

	public ElementGUIItemListQC(Element parent, String id, Need need, Text editorDescription) {
		super(ConfigQC.globalGuiItems, true, parent, id, need, editorDescription);
	}

	// ----- element
	@Override
	protected ElementGUIItem createLocalElement(String elementId) {
		return new ElementGUIItem(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.CHEST;
	}

}
