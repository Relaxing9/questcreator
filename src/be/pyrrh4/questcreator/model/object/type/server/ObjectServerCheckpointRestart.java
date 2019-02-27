package be.pyrrh4.questcreator.model.object.type.server;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.Goto;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerCheckpointRestart extends AbstractTimerQuestObject {

	// base
	public ObjectServerCheckpointRestart(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_CHECKPOINT_RESTART, LocationSetting.Need.USELESS);
		registerSetting(new SettingString("branch_id", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHECKPOINTBRANCHLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// invalid branch
		String branchId = getSettingString("branch_id").getParsed(quest.getLeader().getPlayer());
		BranchProgression branch = quest.getCurrentBranch(branchId);
		if (branch == null) {
			QuestCreator.inst().error("Couldn't resume quest to checkpoint for branch " + branchId + " (branch doesn't exist or isn't active) in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		// invalid checkpoint
		QObject obj = quest.getValidBranchObject(branch.getBranchId(), branch.getLatestCheckpointId());
		if (!obj.getType().equals(QObjectType.SERVER_CHECKPOINT_CREATE)) {
			QuestCreator.inst().error("Couldn't resume quest to checkpoint " + branch.getLatestCheckpointId() + " (not a checkpoint object) for branch " + branch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		// set restart goto
		Goto restartGoto = ((ObjectServerCheckpointCreate) obj).getSettingGoto("restart_goto").getParsed(quest.getLeader().getPlayer());
		if (restartGoto != null) branch.getCurrentObjects().setCustomGoto(restartGoto);
		// log
		QuestCreator.inst().advancedDebug("Restarting to checkpoint " + obj.getId() + " for branch " + branch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
