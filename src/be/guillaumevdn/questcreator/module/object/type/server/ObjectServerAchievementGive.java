package be.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Achievement;
import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.QuestUserRole;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import be.guillaumevdn.gcore.lib.util.Utils;

public class ObjectServerAchievementGive extends TimerObject {

	// base
	private PPEnum<Achievement> achievementType = addComponent(new PPEnum<Achievement>("achievement_type", this, null, Achievement.class, "achievement type", true, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ACHIEVEMENTLORE.getLines()));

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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		Achievement achievementType = getAchievementType(leader);
		for (Player player : UserInfo.getOnlinePlayers(quest.getUsers(getForLeaderOnly(leader) ? Utils.asList(QuestUserRole.LEADER) : null))) {
			if (!player.hasAchievement(achievementType)) {
				player.awardAchievement(achievementType);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
