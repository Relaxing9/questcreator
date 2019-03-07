package be.pyrrh4.questcreator.model.activator.type;

import java.util.List;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.model.activator.Activator;
import be.pyrrh4.questcreator.model.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;

public class ActivatorDisabled extends Activator {

	// base
	public ActivatorDisabled(String id, Parseable parent, String typeName, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.DISABLED, Utils.asList(StartCause.PLUGIN), parent, typeName, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
