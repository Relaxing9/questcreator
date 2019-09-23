package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.DistanceObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectPlayerWalk extends TimerObject implements DistanceObject {

	// base
	private PPEnum<WalkType> walkType = addComponent(new PPEnum<WalkType>("walk_type", this, "WALK_TO", WalkType.class, "walk type", false, SETTINGS_SLOT_START, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WALKTYPELORE.getLines()));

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
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		if (getDistance(quest, affected) == 0D) {
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			// progress
			progress.setCurrent(1D);
			return BranchProgressAttemptResult.COMPLETE;
		}
		return BranchProgressAttemptResult.NONE;
	}

	@Override
	public double getDistance(Quest quest, List<Player> affected) {
		Player leader = quest.getLeader().toPlayer();
		WalkType walkType = getWalkType(leader);
		if (walkType != null) {
			// walk to
			if (walkType.equals(WalkType.WALK_TO)) {
				// check remaining distance
				double remaining = 0D;
				for (Player pl : affected) {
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
				for (Player pl : affected) {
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
