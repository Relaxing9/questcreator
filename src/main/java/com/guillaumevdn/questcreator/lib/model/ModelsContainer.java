package com.guillaumevdn.questcreator.lib.model;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class ModelsContainer extends ElementsContainer<ElementModel> {

	public ModelsContainer() {
		super(QuestCreator.inst(), "quest model", ElementModel.class, QuestCreator.inst().getDataFile("quest_models/"));
	}

	@Override
	protected ElementModel createElement(File file, String id) {
		return new ElementModel(file, id);
	}

}
