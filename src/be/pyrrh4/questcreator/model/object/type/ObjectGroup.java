package be.pyrrh4.questcreator.model.object.type;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingStringList;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.Goto;
import be.pyrrh4.questcreator.model.object.QObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectGroup extends QObject {

	// base
	public ObjectGroup(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.GROUP, LocationSetting.Need.USELESS);
		registerSetting(new SettingEnum<ObjectGroup.Type>("group_type", "ALL_OBJECTS", false, ObjectGroup.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPTYPELORE.getLines()));
		registerSetting(new SettingStringList("group_objects", Utils.emptyList(), true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GROUPOBJECTSLORE.getLines()));
		registerSetting(new SettingBoolean("execution_order", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXECUTIONORDERLORE.getLines()));
	}

	// get
	public ObjectGroup.Type getGroupType(Player parsing) {
		return getSettingEnum("group_type", ObjectGroup.Type.class).getParsed(parsing);
	}
	
	public List<String> getGroupObjects(Player parsing) {
		return getSettingStringList("group_objects").getParsed(parsing);
	}

	public Boolean getExecutionOrder(Player parsing) {
		return getSettingBoolean("execution_order").getParsed(parsing);
	}

	// base : custom goto
	private transient Goto customGoto = null;
	public Goto getCustomGoto() {
		return customGoto;
	}
	public void setCustomGoto(Goto customGoto) {
		this.customGoto = customGoto;
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult progress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, Event rawEvent, Player player) {
		return CallResult.NONE;
	}

	// type
	// TODO : remove this type thing, and add a numeric setting
	public static enum Type {
		/**
		 * the group contains multiple objects and they all need to be completed to continue
		 */
		ALL_OBJECTS,
		/**
		 * the group contains multiple objects and only one has to be completed to continue
		 */
		SINGLE_OBJECT;
	}

}
