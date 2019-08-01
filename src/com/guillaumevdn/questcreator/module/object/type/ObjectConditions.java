package com.guillaumevdn.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.util.parseable.container.CPConditions;
import com.guillaumevdn.questcreator.util.parseable.container.CPConditions.TakeContext;

public class ObjectConditions extends TimerObject {

	// base
	private CPConditions conditions = addComponent(new CPConditions("conditions", this, true, false, SETTINGS_SLOT_START, EditorGUI.ICON_CONDITION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE.getLines()));

	public ObjectConditions(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.CONDITIONS, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPConditions getConditions() {
		return conditions;
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// location setting
		Player leader = quest.getLeader().toPlayer();
		if (!getLocation().isValid(leader, leader)) {
			return CallResult.NONE;
		}
		// success
		if (conditions.isValid(quest, false)) {
			// take
			conditions.take(quest, TakeContext.AFTER_COMPLETION);
			// complete
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		// fail
		else {
			Goto failGoto = conditions.getGotoIfNotValid(leader);
			if (failGoto != null && !failGoto.getType().equals(Goto.Type.NONE)) {
				activeBranch.getActiveObject().setCustomGoto(failGoto);
				progress.setCurrent(1D);
				return CallResult.COMPLETE;
			}
		}
		// no fail goto, so just wait until the conditions are completed
		return CallResult.NONE;
	}

}
