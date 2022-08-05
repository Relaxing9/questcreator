package com.guillaumevdn.questcreator.lib.functional;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class FunctionalModelsContainer extends ElementsContainer<ElementFunctionalModel> {

	public FunctionalModelsContainer() {
		super(QuestCreator.inst(), "functional quest model", ElementFunctionalModel.class, QuestCreator.inst().getDataFile("quest_models_functional/"));
	}

	@Override
	protected ElementFunctionalModel createElement(File file, String id) {
		return new ElementFunctionalModel(file, id);
	}

}
