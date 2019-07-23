package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPTitle;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerTitleSend extends TimerObject {

	// base
	private CPTitle title = addComponent(new CPTitle("title", this, true, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TITLELORE.getLines()));

	public ObjectServerTitleSend(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_TITLE_SEND, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPTitle getTitle() {
		return title;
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
		Player leader = quest.getLeader().toPlayer();
		title.getParsed(leader).send(affected, quest.getMessageReplacers(true, true));
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
