package be.pyrrh4.questcreator.model.category.activator.type;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.category.activator.Activator;
import be.pyrrh4.questcreator.model.category.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;

public class ActivatorDelay extends Activator {

	// base
	public ActivatorDelay(Loadable<?> parent, String id) {
		super(parent, id, ActivatorType.DELAY, Utils.asList(StartCause.AUTO_START, StartCause.COMMAND, StartCause.COMMAND_ADMIN, StartCause.PLUGIN));
		registerSetting(new SettingInteger("delay", "10000", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_DELAYLORE.getLines()));
	}

}
