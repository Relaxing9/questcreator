package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;

public class ObjectServerCheckpointCreate extends TimerObject {

	// base
	private PPGoto restartGoto = addComponent(new PPGoto("restart_goto", this, null, true, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_GOTO, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RESTARTGOTOLORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// progress conditions
		if (!checkAndTakeProgressConditions(quest)) {
			return CallResult.NONE;
		}
		// progress
		// set checkpoingue
		activeBranch.setLatestCheckpointId(this.getId());
		// log
		QuestCreator.inst().pluginLog(quest, activeBranch.getIndividual() == null ? null : "for individual " + activeBranch.getIndividual(), activeBranch.getBranchId(), getId(), null, "Created checkpoint");
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
