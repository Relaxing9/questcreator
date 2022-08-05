package com.guillaumevdn.questcreator.lib.gui;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;

/**
 * @author GuillaumeVDN
 */
public class RankingGUIElement extends ElementGUIQC {

	private ElementString itemRankedName = addString("item_ranked_name", Need.required(), null);
	private ElementStringList itemRankedLore = addStringList("item_ranked_lore", Need.required(), null);
	private ElementString itemUnrankedName = addString("item_unranked_name", Need.required(), null);
	private ElementStringList itemUnrankedLore = addStringList("item_unranked_lore", Need.required(), null);

	public RankingGUIElement(File file, String id) {
		super(file, id);
	}

	public ElementString getItemRankedName() {
		return itemRankedName;
	}

	public ElementStringList getItemRankedLore() {
		return itemRankedLore;
	}

	public ElementString getItemUnrankedName() {
		return itemUnrankedName;
	}

	public ElementStringList getItemUnrankedLore() {
		return itemUnrankedLore;
	}

}
