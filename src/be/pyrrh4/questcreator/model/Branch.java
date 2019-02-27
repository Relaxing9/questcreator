package be.pyrrh4.questcreator.model;

import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.loadable.QCLoadable;
import be.pyrrh4.questcreator.loadable.setting.complex.ObjectListSetting;
import be.pyrrh4.questcreator.model.object.QObject;

/**
 * Represents the configuration and data of a quest branch
 */
public class Branch extends QCLoadable<Branch> {

	// base
	public Branch(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
		registerSetting(new SettingString("name", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_NAMELORE.getLines()));
		registerSetting(new SettingBoolean("auto_start", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_AUTOSTARTLORE.getLines()));
		registerSetting(new SettingBoolean("mandatory", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_MANDATORYLORE.getLines()));
		registerSetting(new SettingString("starts_at", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_STARTSATLORE.getLines()));
		registerSetting(new ObjectListSetting(this, "objects", true, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_BRANCH_OBJECTSLORE.getLines()));
	}

	// get
	public String getName(Player parsing) {
		return getSettingString("name").getParsed(parsing);
	}

	public Boolean getAutoStart(Player parsing) {
		return getSettingBoolean("auto_start").getParsed(parsing);
	}

	public Boolean getMandatory(Player parsing) {
		return getSettingBoolean("mandatory").getParsed(parsing);
	}

	public String getStartsAt(Player parsing) {
		return getSettingString("starts_at").getParsed(parsing);
	}

	public Map<String, QObject> getObjects() {
		return getLoadSetting("objects", ObjectListSetting.class).list();
	}

	public QObject getObject(String id) {
		return getObjects().get(id);
	}

}
