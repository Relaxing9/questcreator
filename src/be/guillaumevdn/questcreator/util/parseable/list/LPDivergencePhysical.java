package be.guillaumevdn.questcreator.util.parseable.list;

import java.util.List;

import be.guillaumevdn.questcreator.module.object.DivergencePhysical;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.ListParseable;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.data.DataLink;
import be.guillaumevdn.gcore.lib.parseable.data.RegularDataLink;

public class LPDivergencePhysical extends ListParseable<DivergencePhysical> {

	// base
	public LPDivergencePhysical(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "physical divergence", CaseType.LOWER, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public DivergencePhysical createElement(String elementId) {
		// create data
		DataLink data;
		if (getLastData() instanceof RegularDataLink) {
			RegularDataLink compact = (RegularDataLink) getLastData();
			data = new RegularDataLink(null, compact.getPlugin(), compact.getSuperId(), compact.getConfig(), compact.getPath() + "." + elementId);
		} else if (getLastData() instanceof RegularDataLink) {
			RegularDataLink compact = (RegularDataLink) getLastData();
			data = new RegularDataLink(null, compact.getPlugin(), compact.getSuperId(), compact.getConfig(), compact.getPath() + "." + elementId);
		} else {
			return null;
		}
		// create
		DivergencePhysical element = new DivergencePhysical(elementId, this, false, -1, getEditorIcon(), getEditorDescription());
		data.setComponent(element);
		element.setLastData(data);
		element.load(data);
		return element;
	}

	@Override
	public DivergencePhysical loadElement(String elementId, DataLink data) {
		// create
		DivergencePhysical element = new DivergencePhysical(elementId, this, false, -1, getEditorIcon(), getEditorDescription());
		data.setComponent(element);
		element.setLastData(data);
		element.load(data);
		addElement(element);
		return element;
	}

}
