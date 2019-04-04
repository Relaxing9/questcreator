package com.guillaumevdn.questcreator.module.activator.type;

import java.util.List;

import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ActivatorType;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;

public class ActivatorDisabled extends Activator {

	// base
	public ActivatorDisabled(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.DISABLED, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
