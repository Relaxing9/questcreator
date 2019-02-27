package be.pyrrh4.questcreator.model.category.activator.type;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingWorld;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.category.activator.Activator;
import be.pyrrh4.questcreator.model.category.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;

public class ActivatorWGRegion extends Activator {

	// base
	public ActivatorWGRegion(Loadable<?> parent, String id) {
		super(parent, id, ActivatorType.WORLDGUARD_REGION, Utils.asList(StartCause.AUTO_START, StartCause.COMMAND, StartCause.COMMAND_ADMIN, StartCause.PLUGIN));
		registerSetting(new SettingWorld("world", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_WORLDLORE.getLines()));
		registerSetting(new SettingString("region", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_REGIONLORE.getLines()));
	}

}
