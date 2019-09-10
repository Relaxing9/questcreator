package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerCameraModeToggle extends TimerObject {

	// base
	private PPBoolean toggle = addComponent(new PPBoolean("toggle", this, "false", true, SETTINGS_SLOT_START, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CAMERATOGGLELORE.getLines()));

	public ObjectServerCameraModeToggle(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_CAMERA_MODE_TOGGLE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPBoolean getToggle() {
		return toggle;
	}

	public Boolean getToggle(Player parser) {
		return toggle.getParsedValue(parser);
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
		// set camera mode
		Player leader = quest.getLeader().toPlayer();
		Boolean toggle = getToggle(leader);
		quest.setCameraMode(toggle);
		// log
		QuestCreator.inst().pluginLog(quest, activeBranch.getIndividual() == null ? null : "for individual " + activeBranch.getIndividual(), activeBranch.getBranchId(), getId(), null, (toggle ? "Enabling" : "Disabling") + " camera mode");
		// return
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
