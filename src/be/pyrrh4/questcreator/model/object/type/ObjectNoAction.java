package be.pyrrh4.questcreator.model.object.type;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectNoAction extends AbstractTimerQuestObject {

	// base
	public ObjectNoAction(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.NO_ACTION, LocationSetting.Need.USELESS);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
