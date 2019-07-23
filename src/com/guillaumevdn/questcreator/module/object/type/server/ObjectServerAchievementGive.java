package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Achievement;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerAchievementGive extends TimerObject {

	// base
	private PPEnum<Achievement> achievementType = addComponent(new PPEnum<Achievement>("achievement_type", this, null, Achievement.class, "achievement type", true, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ACHIEVEMENTLORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// progress conditions
		if (!checkAndTakeProgressConditions(quest)) {
			return CallResult.NONE;
		}
		// progress
		Player leader = quest.getLeader().toPlayer();
		Achievement achievementType = getAchievementType(leader);
		for (Player player : affected) {
			if (!player.hasAchievement(achievementType)) {
				player.awardAchievement(achievementType);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
