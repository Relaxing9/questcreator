package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerCheckpointRestart extends TimerObject {

	// base
	private PPString branchId = addComponent(new PPString("branch_id", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_BRANCH, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHECKPOINTBRANCHLORE.getLines()));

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
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// invalid branch
		Player leader = quest.getLeader().toPlayer();
		String branchId = getBranchId(leader);
		ActiveBranch branch = quest.getCurrentBranch(branchId);
		if (branch == null) {
			QuestCreator.inst().error("Couldn't resume quest to checkpoint for branch " + branchId + " (branch doesn't exist or isn't active) in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
			progress.setCurrent(1D);
			return BranchProgressAttemptResult.COMPLETE;
		}
		// invalid object
		String objectId = branch.getLatestCheckpointId();
		QObject obj = branch.getBranch().getObject(objectId);
		if (obj == null) {
			QuestCreator.inst().error("Couldn't resume quest to checkpoint for branch " + branchId + " at object " + objectId + " (object doesn't exist) in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
			progress.setCurrent(1D);
			return BranchProgressAttemptResult.COMPLETE;
		}
		// invalid checkpoint
		if (!obj.getType().equals(QObjectType.SERVER_CHECKPOINT_CREATE)) {
			QuestCreator.inst().error("Couldn't resume quest to checkpoint " + branch.getLatestCheckpointId() + " (not a checkpoint object) for branch " + branch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
			progress.setCurrent(1D);
			return BranchProgressAttemptResult.COMPLETE;
		}
		// set restart goto
		Goto restartGoto = ((ObjectServerCheckpointCreate) obj).getRestartGoto(leader);
		if (restartGoto != null) branch.getActiveObject().setCustomGoto(restartGoto);
		// log
		QuestCreator.inst().pluginLog(quest, branch.getIndividual() == null ? null : "for individual " + branch.getIndividual(), branch.getBranchId(), obj.getId(), null, "Restarted to this checkpoint");
		// return
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
