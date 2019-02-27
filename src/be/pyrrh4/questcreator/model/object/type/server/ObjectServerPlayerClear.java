package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerPlayerClear extends AbstractTimerQuestObject {

	// base
	public ObjectServerPlayerClear(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_PLAYER_CLEAR, LocationSetting.Need.USELESS);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			pl.getInventory().clear();
			pl.updateInventory();
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
