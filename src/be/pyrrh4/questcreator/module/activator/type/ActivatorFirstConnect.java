package be.pyrrh4.questcreator.module.activator.type;

import java.util.List;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.questcreator.module.activator.Activator;
import be.pyrrh4.questcreator.module.activator.ActivatorType;

public class ActivatorFirstConnect extends Activator {

	// base
	public ActivatorFirstConnect(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.FIRST_CONNECT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
