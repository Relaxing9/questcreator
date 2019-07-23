package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerCameraModeToggle extends TimerObject {

	// base
	private PPBoolean toggle = addComponent(new PPBoolean("toggle", this, "false", true, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CAMERATOGGLELORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// progress conditions
		if (!checkAndTakeProgressConditions(quest)) {
			return CallResult.NONE;
		}
		// progress
		// set camera mode
		Player leader = quest.getLeader().toPlayer();
		Boolean toggle = getToggle(leader);
		quest.setCameraMode(toggle);
		// log
		QuestCreator.inst().pluginLog(quest, activeBranch.getIndividual() == null ? null : "for individual " + activeBranch.getIndividual(), activeBranch.getBranchId(), getId(), null, (toggle ? "Enabling" : "Disabling") + " camera mode");
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
