package com.guillaumevdn.questcreator.lib.condition.element;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class GlobalConditions extends ElementsContainer<ElementGlobalCondition> {

	public GlobalConditions() {
		super(QuestCreator.inst(), "global condition", ElementGlobalCondition.class, QuestCreator.inst().getDataFile("global_conditions/"));
	}

	@Override
	protected ElementGlobalCondition createElement(File file, String id) {
		return new ElementGlobalCondition(file, id);
	}

}
