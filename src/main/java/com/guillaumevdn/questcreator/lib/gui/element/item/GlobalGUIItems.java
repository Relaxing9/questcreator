package com.guillaumevdn.questcreator.lib.gui.element.item;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class GlobalGUIItems extends ElementsContainer<ElementGlobalGUIItem> {

	public GlobalGUIItems() {
		super(QuestCreator.inst(), "global GUI item", ElementGlobalGUIItem.class, QuestCreator.inst().getDataFile("global_gui_items/"));
	}

	@Override
	protected ElementGlobalGUIItem createElement(File file, String id) {
		return new ElementGlobalGUIItem(file, id);
	}

}
