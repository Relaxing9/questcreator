package com.guillaumevdn.questcreator.lib.coop;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;

/**
 * @author GuillaumeVDN
 */
public class CoopGUICoopElement extends ElementGUIQC {

	private ElementGUIItem itemLeave = add(new ElementGUIItem(this, "item_leave", Need.required(), null));
	private ElementString itemPlayerLeaderName = addString("item_player_leader_name", Need.required(), null);
	private ElementStringList itemPlayerLeaderLore = addStringList("item_player_leader_lore", Need.required(), null);
	private ElementString itemPlayerCoopName = addString("item_player_coop_name", Need.required(), null);
	private ElementStringList itemPlayerCoopLore = addStringList("item_player_coop_lore", Need.required(), null);

	public CoopGUICoopElement(File file, String id) {
		super(file, id);
	}

	public ElementGUIItem getItemLeave() {
		return itemLeave;
	}

	public ElementString getItemPlayerLeaderName() {
		return itemPlayerLeaderName;
	}

	public ElementStringList getItemPlayerLeaderLore() {
		return itemPlayerLeaderLore;
	}

	public ElementString getItemPlayerCoopName() {
		return itemPlayerCoopName;
	}

	public ElementStringList getItemPlayerCoopLore() {
		return itemPlayerCoopLore;
	}

}
