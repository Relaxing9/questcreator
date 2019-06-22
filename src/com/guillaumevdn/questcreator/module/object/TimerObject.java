package com.guillaumevdn.questcreator.module.object;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.QuestUserRole;

/**
 * Represents a quest object that reacts to a timer call (null event and player)
 */
public abstract class TimerObject extends QObject {

	// base
	public TimerObject(String id, QObjectType type, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, type, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// progress
	@Override
	public CallResult progress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, Event rawEvent, Player player, boolean playerChecks) {
		if (rawEvent == null && player == null) {
			// individual branch
			List<UserInfo> affectedUsers = new ArrayList<UserInfo>();
			if (activeBranch != null && activeBranch.getIndividual() != null) {
				Player individual = activeBranch.getIndividual().toPlayer();
				if (individual == null) {// not online
					return CallResult.NONE;
				}
				affectedUsers.add(new UserInfo(individual));
			}
			// general branch
			else {
				Player leader = quest.getLeader().toPlayer();
				QuestUserRole restrictedRole = getOnlyForRole(leader);
				affectedUsers.addAll(quest.getUsers(restrictedRole));
			}
			// progress chance
			Integer progressChance = getProgressChance(quest.getLeader().toPlayer());
			if (progressChance != null && progressChance >= 0 && progressChance < 100 && Utils.random(0, 99) >= progressChance) {
				return CallResult.NONE;
			}
			// progress conditions
			if (!getProgressConditions().isValid(quest, false)) {
				return CallResult.NONE;
			}
			// check progress
			return checkProgress(quest, activeBranch, progress, affectedUsers, UserInfo.getOnlinePlayers(affectedUsers));
		}
		return CallResult.NONE;
	}

	// abstract
	/**
	 * Checks for progress and eventually progress the quest
	 * <br>This method is usually called after {@link #progress(Quest, BranchProgression, ObjectProgression, Event, Player, boolean)}
	 */
	public abstract CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected);

	// clone
	protected TimerObject() {
		super();
	}

	@Override
	public TimerObject clone() {
		return (TimerObject) super.clone();
	}

}
