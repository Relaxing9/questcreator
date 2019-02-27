package be.pyrrh4.questcreator.model.object;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.loadable.QCLoadable;
import be.pyrrh4.questcreator.loadable.setting.SettingGoto;
import be.pyrrh4.questcreator.loadable.setting.complex.ConditionListSetting;
import be.pyrrh4.questcreator.model.Goto;
import be.pyrrh4.questcreator.model.object.type.ObjectConditions;

public class Divergence extends QCLoadable<Divergence> {

	// base
	public Divergence(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
		registerSetting(new SettingString("text", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCETEXTLORE.getLines()));
		registerSetting(new SettingString("redo_text", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCEREDOTEXTLORE.getLines()));
		registerSetting(new SettingGoto("goto", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCEGOTOLORE.getLines()));
		registerSetting(new SettingEnum<ObjectConditions.Type>("conditions_type", "ALL_CORRECT", false, ObjectConditions.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSTYPELORE.getLines()));
		registerSetting(new ConditionListSetting(this, "conditions", false, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DIVERGENCECONDITIONSLORE.getLines()));
	}

	// get
	public String getText(Player parsing) {
		return getSettingString("text").getParsed(parsing);
	}

	public String getRedoText(Player parsing) {
		return getSettingString("redo_text").getParsed(parsing);
	}

	public Goto getGoto(Player parsing) {
		return getSettingGoto("goto").getParsed(parsing);
	}

	public ObjectConditions.Type getConditionsType(Player parsing) {
		return getSettingEnum("conditions_type", ObjectConditions.Type.class).getParsed(parsing);
	}

	public ConditionListSetting getConditions() {
		return getLoadSetting("conditions", ConditionListSetting.class);
	}

}
