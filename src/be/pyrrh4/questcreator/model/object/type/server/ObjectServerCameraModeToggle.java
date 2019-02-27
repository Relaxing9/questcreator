package be.pyrrh4.questcreator.model.object.type.server;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerCameraModeToggle extends AbstractTimerQuestObject {

	// base
	public ObjectServerCameraModeToggle(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_CAMERA_MODE_TOGGLE, LocationSetting.Need.USELESS);
		registerSetting(new SettingBoolean("toggle", "false", true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CAMERATOGGLELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// set camera mode
		Boolean toggle = getSettingBoolean("toggle").getParsed(quest.getLeader().getPlayer());
		quest.setCameraMode(toggle);
		// log
		QuestCreator.inst().advancedDebug((toggle ? "Enabling" : "Disabling") + " camera mode in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
