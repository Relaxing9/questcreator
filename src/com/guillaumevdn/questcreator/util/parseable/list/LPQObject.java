package com.guillaumevdn.questcreator.util.parseable.list;

import java.util.List;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.ListParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.ParseableContainment;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;

public class LPQObject extends ListParseable<QObject> implements ParseableContainment<QObject> {

	// base
	public LPQObject(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest object", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public QObject createElement(String elementId) {
		// create data
		ConfigData data = new ConfigData(getLastData().getPlugin(), getLastData().getSuperId(), getLastData().getConfig(), getLastData().getPath().isEmpty() ? elementId : getLastData().getPath() + "." + elementId, getLastData().isSilent());
		// create
		QObject element = QObjectType.NO_ACTION.createNew(elementId, this, data, false, false, -1, getEditorIcon(), null, false);
		// load, add and return
		element.load(data);
		addElement(element);
		return element;
	}

	@Override
	public QObject loadElement(String elementId, ConfigData data) {
		// create
		QObject element = QObject.load(elementId, this, data, false, -1, getEditorIcon(), null);
		// add and return
		if (element != null) {
			addElement(element);
		}
		return element;
	}

	@Override
	public void replaceContaining(QObject object) {
		addElement(object);
	}

}
