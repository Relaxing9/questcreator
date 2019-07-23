package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Replacer;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.versioncompat.Compat;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerActionbarSend extends TimerObject {

	// base
	private PPString actionbar = addComponent(new PPString("actionbar", this, "&a&lEver heard about QuestCreator ? :D", false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONBARLORE.getLines()));

	public ObjectServerActionbarSend(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_ACTIONBAR_SEND, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getActionbar() {
		return actionbar;
	}

	public String getActionbar(Player leader) {
		return actionbar.getParsedValue(leader);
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
		String actionbar = getActionbar(leader);
		String line = Utils.fillPlaceholderAPI(quest.getLeader().toPlayer(), new Replacer(quest.getMessageReplacers(true, true)).apply(actionbar));
		for (Player pl : affected) {
			Compat.INSTANCE.sendActionBar(pl, line);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
