package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;

public class ObjectServerPlayerTeleport extends TimerObject {

	// base
	public ObjectServerPlayerTeleport(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_PLAYER_TELEPORT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// teleport
		if (getLocation().canGetRandom()) {
			Player leader = quest.getLeader().toPlayer();
			for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
				pl.teleport(getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers(QuestUserRole.PLAYER)), leader));
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
