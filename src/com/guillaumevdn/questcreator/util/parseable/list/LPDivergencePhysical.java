package com.guillaumevdn.questcreator.util.parseable.list;

import java.util.List;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.ListParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.questcreator.module.object.DivergencePhysical;

public class LPDivergencePhysical extends ListParseable<DivergencePhysical> {

	// base
	public LPDivergencePhysical(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "physical divergence", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public DivergencePhysical createElement(String elementId) {
		// create data
		ConfigData data = new ConfigData(getLastData().getPlugin(), getLastData().getSuperId(), getLastData().getConfig(), getLastData().getPath().isEmpty() ? elementId : getLastData().getPath() + "." + elementId, getLastData().isSilent());
		// create
		DivergencePhysical element = new DivergencePhysical(elementId, this, false, -1, getEditorIcon(), getEditorDescription());
		// load, add and return
		element.load(data);
		addElement(element);
		return element;
	}

	@Override
	public DivergencePhysical loadElement(String elementId, ConfigData data) {
		// create
		DivergencePhysical element = new DivergencePhysical(elementId, this, false, -1, getEditorIcon(), getEditorDescription());
		// load, add and return
		element.load(data);
		addElement(element);
		return element;
	}

}
