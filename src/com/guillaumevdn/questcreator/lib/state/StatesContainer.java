package com.guillaumevdn.questcreator.lib.state;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class StatesContainer extends ElementsContainer<ElementState> {

	public StatesContainer() {
		super(QuestCreator.inst(), "quest state", ElementState.class, QuestCreator.inst().getDataFile("quest_states/"));
	}

	@Override
	protected ElementState createElement(File file, String id) {
		return new ElementState(file, id);
	}

}
