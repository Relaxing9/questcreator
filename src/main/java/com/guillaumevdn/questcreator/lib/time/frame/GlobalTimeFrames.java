package com.guillaumevdn.questcreator.lib.time.frame;

import java.io.File;

import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class GlobalTimeFrames extends ElementsContainer<ElementGlobalTimeFrame> {

	public GlobalTimeFrames() {
		super(QuestCreator.inst(), "global time frame", ElementGlobalTimeFrame.class, QuestCreator.inst().getDataFile("global_time_frames/"));
	}

	@Override
	protected ElementGlobalTimeFrame createElement(File file, String id) {
		return new ElementGlobalTimeFrame(file, id);
	}

}
