package be.pyrrh4.questcreator.util.parseable.list;

import java.util.List;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.ListParseable;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.data.DataLink;
import be.pyrrh4.pyrcore.lib.parseable.data.RegularDataLink;
import be.pyrrh4.questcreator.module.object.QObject;
import be.pyrrh4.questcreator.module.object.QObjectType;

public class LPQObject extends ListParseable<QObject> {

	// base
	public LPQObject(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest object", CaseType.LOWER, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public QObject createElement(String elementId) {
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
		return QObjectType.NO_ACTION.createNew(elementId, getParent(), data, false, -1, getEditorIcon(), null);
	}

	@Override
	public QObject loadElement(String elementId, DataLink data) {
		QObject element = QObject.load(elementId, this, data, false, -1, getEditorIcon(), null);
		if (element != null) {
			addElement(element);
		}
		return element;
	}

}
