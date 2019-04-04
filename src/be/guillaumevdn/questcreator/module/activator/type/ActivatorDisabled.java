package be.guillaumevdn.questcreator.module.activator.type;

import java.util.List;

import be.guillaumevdn.questcreator.module.activator.Activator;
import be.guillaumevdn.questcreator.module.activator.ActivatorType;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;

public class ActivatorDisabled extends Activator {

	// base
	public ActivatorDisabled(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.DISABLED, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
