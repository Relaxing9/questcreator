package com.guillaumevdn.questcreator.lib.object.element;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class GlobalQuestObjects extends ElementsContainer<ElementGlobalQuestObject> {

	public GlobalQuestObjects() {
		super(QuestCreator.inst(), "global quest object", ElementGlobalQuestObject.class, QuestCreator.inst().getDataFile("global_objects/"));
	}

	@Override
	protected ElementGlobalQuestObject createElement(File file, String id) {
		return new ElementGlobalQuestObject(file, id);
	}

}
