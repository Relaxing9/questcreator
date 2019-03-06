package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.Goto;
import be.pyrrh4.questcreator.model.object.QObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerCheckpointRestart extends TimerObject {

	// base
	private PPString branchId = addComponent(new PPString("branch_id", this, null, true, 18, EditorGUI.ICON_BRANCH, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHECKPOINTBRANCHLORE.getLines()));

	public ObjectServerCheckpointRestart(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_CHECKPOINT_RESTART, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getBranchId() {
		return branchId;
	}

	public String getBranchId(Player parser) {
		return branchId.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// invalid branch
		Player leader = quest.getLeader().getPlayer();
		String branchId = getBranchId(leader);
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
		Goto restartGoto = ((ObjectServerCheckpointCreate) obj).getRestartGoto(leader);
		if (restartGoto != null) branch.getCurrentObjects().setCustomGoto(restartGoto);
		// log
		QuestCreator.inst().advancedDebug("Restarting to checkpoint " + obj.getId() + " for branch " + branch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
