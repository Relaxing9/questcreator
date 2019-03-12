package be.pyrrh4.questcreator.util.parseable.list;

import java.util.List;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ListParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.data.DataLink;
import be.pyrrh4.pyrcore.lib.parseable.data.RegularDataLink;
import be.pyrrh4.questcreator.module.condition.Condition;
import be.pyrrh4.questcreator.module.condition.ConditionType;

public class LPCondition extends ListParseable<Condition> {

	// base
	public LPCondition(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "condition", CaseType.LOWER, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public Condition createElement(String elementId) {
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
		return ConditionType.MONEY.createNew(elementId, getParent(), data, false, -1, getEditorIcon(), null);
	}

	@Override
	public Condition loadElement(String elementId, DataLink data) {
		Condition element = Condition.load(elementId, this, data, false, -1, getEditorIcon(), null);
		if (element != null) {
			addElement(element);
		}
		return element;
	}

}
