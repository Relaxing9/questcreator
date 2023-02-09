package com.guillaumevdn.questcreator.lib.activator;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;

/**
 * @author GuillaumeVDN
 */
public class ActivatorPhysicalStartConfirmGUIElement extends ElementGUIQC {

	private ElementGUIItem itemConfirm = add(new ElementGUIItem(this, "item_confirm", Need.required(), null));
	private ElementGUIItem itemCancel = add(new ElementGUIItem(this, "item_cancel", Need.optional(), null));

	public ActivatorPhysicalStartConfirmGUIElement(File file, String id) {
		super(file, id);
	}

	public ElementGUIItem getItemConfirm() {
		return itemConfirm;
	}

	public ElementGUIItem getItemCancel() {
		return itemCancel;
	}

}
