package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectPlayerSneak extends TimerObject {

	// base
	private PPInteger time = addComponent(new PPInteger("time", this, "1", 1, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE.getLines()));

	public ObjectPlayerSneak(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_SNEAK, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getTime() {
		return time;
	}

	public Integer getTime(Player parser) {
		return time.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression initializedBranch, ObjectProgression progress) {
		progress.setGoal(getTime(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// not sneaking
		if (!isSneaking(quest)) {
			return CallResult.NONE;
		}
		// progress
		progress.alterCurrent(1d);
		return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
	}

	private boolean isSneaking(Quest quest) {
		// get affected players
		Player leader = quest.getLeader().toPlayer();
		QuestUserRole restrictedRole = getOnlyForRole(leader);
		List<Player> affected = Utils.asList(UserInfo.getOnlinePlayers(quest.getUsers(restrictedRole)));
		// check players
		for (Player player : affected) {
			if (!player.isSneaking()) {
				return false;
			}
		}
		// all sneaking
		return true;
	}

}
