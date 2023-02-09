package com.guillaumevdn.questcreator.lib.pool;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class PoolsContainer extends ElementsContainer<ElementPool> {

	public PoolsContainer() {
		super(QuestCreator.inst(), "quest pool", ElementPool.class, QuestCreator.inst().getDataFile("quest_pools/"));
	}

	@Override
	protected ElementPool createElement(File file, String id) {
		return new ElementPool(file, id);
	}

}
