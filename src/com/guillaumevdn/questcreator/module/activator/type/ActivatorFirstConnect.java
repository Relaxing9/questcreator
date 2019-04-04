package com.guillaumevdn.questcreator.module.activator.type;

import java.util.List;

import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ActivatorType;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;

public class ActivatorFirstConnect extends Activator {

	// base
	public ActivatorFirstConnect(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.FIRST_CONNECT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
