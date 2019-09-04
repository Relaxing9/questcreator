package com.guillaumevdn.questcreator.util.parseable.list;

import java.util.List;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.ListParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrameType;

public class LPTimeFrame extends ListParseable<TimeFrame> {

	// base
	public LPTimeFrame(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "time frame", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public TimeFrame createElement(String elementId) {
		// create data
		ConfigData data = new ConfigData(getLastData().getPlugin(), getLastData().getSuperId(), getLastData().getConfig(), getLastData().getPath().isEmpty() ? elementId : getLastData().getPath() + "." + elementId, getLastData().isSilent());
		// create
		TimeFrame element = TimeFrameType.DAILY.createNew(elementId, this, data, false, false, -1, getEditorIcon(), null);
		// load, add and return
		element.load(data);
		addElement(element);
		return element;
	}

	@Override
	public TimeFrame loadElement(String elementId, ConfigData data) {
		// create
		TimeFrame element = TimeFrame.load(elementId, this, data, false, -1, getEditorIcon(), null);
		// add and return
		if (element != null) {
			addElement(element);
		}
		return element;
	}

}
