package be.pyrrh4.questcreator.model.category.activator.type;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.model.category.activator.Activator;
import be.pyrrh4.questcreator.model.category.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;

public class ActivatorEnabled extends Activator {

	// base
	public ActivatorEnabled(Loadable<?> parent, String id) {
		super(parent, id, ActivatorType.ENABLED, Utils.asList(StartCause.values()));
	}

}
