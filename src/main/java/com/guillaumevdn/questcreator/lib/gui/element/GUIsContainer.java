package com.guillaumevdn.questcreator.lib.gui.element;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class GUIsContainer extends ElementsContainer<ElementGUIQC> {

	public GUIsContainer() {
		super(QuestCreator.inst(), "GUI", ElementGUIQC.class, QuestCreator.inst().getDataFile("guis/"));
	}

	@Override
	protected ElementGUIQC createElement(File file, String id) {
		return new ElementGUIQC(file, id);
	}

}
