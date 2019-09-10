package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Achievement;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerAchievementGive extends TimerObject {

	// base
	private PPEnum<Achievement> achievementType = addComponent(new PPEnum<Achievement>("achievement_type", this, null, Achievement.class, "achievement type", true, SETTINGS_SLOT_START, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ACHIEVEMENTLORE.getLines()));

	public ObjectServerAchievementGive(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_ACHIEVEMENT_GIVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<Achievement> getAchievementType() {
		return achievementType;
	}

	public Achievement getAchievementType(Player parser) {
		return achievementType.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// progress
		Player leader = quest.getLeader().toPlayer();
		Achievement achievementType = getAchievementType(leader);
		for (Player player : affected) {
			if (!player.hasAchievement(achievementType)) {
				player.awardAchievement(achievementType);
			}
		}
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
