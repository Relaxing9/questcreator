package com.guillaumevdn.questcreator.lib.activator.element;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class ActivatorsContainer extends ElementsContainer<ElementActivator> {

	public ActivatorsContainer() {
		super(QuestCreator.inst(), "quest activator", ElementActivator.class, QuestCreator.inst().getDataFile("quest_activators/"));
	}

	@Override
	protected ElementActivator createElement(File file, String id) {
		return new ElementActivator(file, id);
	}

}
