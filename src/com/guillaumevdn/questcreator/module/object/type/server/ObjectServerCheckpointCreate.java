package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;

public class ObjectServerCheckpointCreate extends TimerObject {

	// base
	private PPGoto restartGoto = addComponent(new PPGoto("restart_goto", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RESTARTGOTOLORE.getLines()));

	public ObjectServerCheckpointCreate(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_CHECKPOINT_CREATE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPGoto getRestartGoto() {
		return restartGoto;
	}

	public Goto getRestartGoto(Player parser) {
		return restartGoto.getParsedValue(parser);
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
		// progress
		// set checkpoingue
		activeBranch.setLatestCheckpointId(this.getId());
		// log
		QuestCreator.inst().pluginLog(quest, activeBranch.getIndividual() == null ? null : "for individual " + activeBranch.getIndividual(), activeBranch.getBranchId(), getId(), null, "Created checkpoint");
		// return
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
