package com.guillaumevdn.questcreator.lib.group;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class GroupsContainer extends ElementsContainer<ElementGroup> {

	public GroupsContainer() {
		super(QuestCreator.inst(), "quest group", ElementGroup.class, QuestCreator.inst().getDataFile("quest_groups/"));
	}

	@Override
	protected ElementGroup createElement(File file, String id) {
		return new ElementGroup(file, id);
	}

}
