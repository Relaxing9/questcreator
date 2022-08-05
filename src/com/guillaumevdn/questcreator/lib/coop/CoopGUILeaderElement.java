package com.guillaumevdn.questcreator.lib.coop;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;

/**
 * @author GuillaumeVDN
 */
public class CoopGUILeaderElement extends ElementGUIQC {

	private ElementGUIItem itemDisband = add(new ElementGUIItem(this, "item_disband", Need.required(), null));
	private ElementGUIItem itemInvite = add(new ElementGUIItem(this, "item_invite", Need.required(), null));
	private ElementGUIItem itemStart = add(new ElementGUIItem(this, "item_start", Need.required(), null));

	public CoopGUILeaderElement(File file, String id) {
		super(file, id);
	}

	public ElementGUIItem getItemDisband() {
		return itemDisband;
	}

	public ElementGUIItem getItemInvite() {
		return itemInvite;
	}

	public ElementGUIItem getItemStart() {
		return itemStart;
	}

}
