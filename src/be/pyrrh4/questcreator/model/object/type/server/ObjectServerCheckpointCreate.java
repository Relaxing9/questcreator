package be.pyrrh4.questcreator.model.object.type.server;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.SettingGoto;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerCheckpointCreate extends AbstractTimerQuestObject {

	// base
	public ObjectServerCheckpointCreate(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_CHECKPOINT_CREATE, LocationSetting.Need.USELESS);
		registerSetting(new SettingGoto("restart_goto", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RESTARTGOTOLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// set checkpoing
		activeBranch.setLatestCheckpointId(this.getId());
		// log
		QuestCreator.inst().advancedDebug("Set latest checkpoint to object " + this.getId() + " for branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
