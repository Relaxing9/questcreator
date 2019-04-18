package com.guillaumevdn.questcreator.util.parseable.list;

import java.util.List;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.ListParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;

public class LPCondition extends ListParseable<Condition> {

	// base
	public LPCondition(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "condition", CaseType.LOWER, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public Condition createElement(String elementId) {
		// create data
		ConfigData data = new ConfigData(getLastData().getPlugin(),
				getLastData().getSuperId(),
				getLastData().getConfig(),
				getLastData().getPath().isEmpty() 
				? elementId : 
					getLastData().getPath() + "." + elementId);
		// create
		Condition element = ConditionType.MONEY.createNew(elementId, getParent(), data, false, false, -1, getEditorIcon(), null);
		// load, add and return
		element.load(data);
		addElement(element);
		return element;
	}

	@Override
	public Condition loadElement(String elementId, ConfigData data) {
		// create
		Condition element = Condition.load(elementId, this, data, false, -1, getEditorIcon(), null);
		// add and return
		if (element != null) {
			addElement(element);
		}
		return element;
	}

}
