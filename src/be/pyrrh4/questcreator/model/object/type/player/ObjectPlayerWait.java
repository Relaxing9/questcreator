package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerWait extends AbstractTimerQuestObject {

	// base
	public ObjectPlayerWait(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_WAIT);
		registerSetting(new SettingInteger("time", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("time").getParsed(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// not everybody is in a valid zone
		LocationSetting loc = getLoadSetting("location");
		Player leader = quest.getLeader().getPlayer();
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			if (!loc.isValid(pl, leader)) {
				return CallResult.NONE;
			}
		}
		// progress
		progress.alterCurrent(1D);
		return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
	}

}
