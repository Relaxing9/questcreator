package be.pyrrh4.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.DistanceQObject;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerWalk extends TimerObject implements DistanceQObject {

	// base
	private PPEnum<WalkType> walkType = addComponent(new PPEnum<WalkType>("walk_type", this, "WALK_TO", WalkType.class, "walk type", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WALKTYPELORE.getLines()));

	public ObjectPlayerWalk(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_WALK, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}
	
	// get
	public PPEnum<WalkType> getWalkType() {
		return walkType;
	}
	
	public WalkType getWalkType(Player parser) {
		return walkType.getParsedValue(parser);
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
		Player leader = quest.getLeader().getPlayer();
		WalkType walkType = getWalkType(leader);
		if (walkType != null) {
			// walk to
			if (walkType.equals(WalkType.WALK_TO)) {
				// check remaining distance
				double remaining = 0D;
				for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
					if (!getLocation().isValid(pl, leader)) {
						double dist = getLocation().getRemainingDistanceFor(pl, leader);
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
				for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
					if (getLocation().isValid(pl, leader)) {
						double dist = getLocation().getRemainingDistanceFor(pl, leader);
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
