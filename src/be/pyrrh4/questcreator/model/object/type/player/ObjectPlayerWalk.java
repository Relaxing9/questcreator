package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QDistanceObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerWalk extends AbstractTimerQuestObject implements QDistanceObject {

	// base
	public ObjectPlayerWalk(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_WALK, LocationSetting.Need.REQUIRED);
		registerSetting(new SettingEnum<WalkType>("walk_type", "WALK_TO", false, WalkType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WALKTYPELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		if (getDistance(quest) == 0D) {
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

	@Override
	public double getDistance(Quest quest) {
		WalkType walkType = getSettingEnum("walk_type", WalkType.class).getParsed(quest.getLeader().getPlayer());
		if (walkType != null) {
			// walk to
			LocationSetting loc = getLoadSetting("location");
			if (walkType.equals(WalkType.WALK_TO)) {
				// check remaining distance
				double remaining = 0D;
				Player leader = quest.getLeader().getPlayer();
				for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
					if (!loc.isValid(pl, leader)) {
						double dist = loc.getRemainingDistanceFor(pl);
						if (dist >= 0D) {
							remaining += dist;
						} else {
							remaining += 1D;
						}
					}
				}
				// return
				return remaining;
			}
			// walk away
			else if (walkType.equals(WalkType.WALK_AWAY_FROM)) {
				// check remaining distance
				double remaining = 0D;
				Player leader = quest.getLeader().getPlayer();
				for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
					if (loc.isValid(pl, leader)) {
						double dist = loc.getRemainingDistanceFor(pl);
						if (dist >= 0D) {
							remaining += dist;
						} else {
							remaining += 1D;
						}
					}
				}
				// return
				return remaining;
			}
		}
		// unknown
		return -1;
	}

	// type
	public static enum WalkType {

		WALK_TO,
		WALK_AWAY_FROM

	}

}
