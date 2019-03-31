package be.pyrrh4.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.QuestUserRole;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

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
			Player leader = quest.getLeader().getPlayer();
			for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
				pl.teleport(getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers(QuestUserRole.PLAYER)), leader));
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
