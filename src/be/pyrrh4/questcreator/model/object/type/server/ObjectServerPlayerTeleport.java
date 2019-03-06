package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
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
			for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
				pl.teleport(getLocation().getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers(QuestUserRole.PLAYER)), leader));
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
