package com.guillaumevdn.questcreator.lib.branch.element;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class GlobalBranches extends ElementsContainer<ElementGlobalBranch> {

	public GlobalBranches() {
		super(QuestCreator.inst(), "global branch", ElementGlobalBranch.class, QuestCreator.inst().getDataFile("global_branches/"));
	}

	@Override
	protected ElementGlobalBranch createElement(File file, String id) {
		return new ElementGlobalBranch(file, id);
	}

}
