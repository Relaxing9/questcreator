package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerPlayerTeleport extends AbstractTimerQuestObject {

	// base
	public ObjectServerPlayerTeleport(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_PLAYER_TELEPORT, LocationSetting.Need.REQUIRED);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// teleport
		LocationSetting loc = getLoadSetting("location");
		if (loc.canGetRandom()) {
			for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
				pl.teleport(loc.getLocationOrRandom(quest.getLeader().getPlayer().getPlayer(), PCUser.getOnlinePlayers(quest.getUsers(QuestUserRole.PLAYER))));
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
