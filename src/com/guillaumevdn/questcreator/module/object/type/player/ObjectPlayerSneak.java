package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;

public class ObjectPlayerSneak extends TimerObject {

	// base
	private PPInteger time = addComponent(new PPInteger("time", this, "1", 1, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMESNEAKLORE.getLines()));
	private transient Map<Quest, Integer> seconds = null;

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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		if (seconds == null) seconds = new HashMap<Quest, Integer>();
		// not sneaking
		if (!isSneaking(quest)) {
			seconds.remove(quest);
			return CallResult.NONE;
		}
		// increment time
		if (seconds.containsKey(quest)) {
			int time = seconds.get(quest);
			progress.setCurrent(++time);
		}
		// initialize
		else {
			seconds.put(quest, 0);
		}
		// done
		if (progress.isComplete()) {
			seconds.remove(quest);
			return CallResult.COMPLETE;
		}
		// progress
		else {
			return CallResult.PROGRESS;
		}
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
