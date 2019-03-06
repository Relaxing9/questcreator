package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.Achievement;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerAchievementGive extends TimerObject {

	// base
	private PPEnum<Achievement> achievementType = addComponent(new PPEnum<Achievement>("achievement_type", this, null, Achievement.class, "achievement type", true, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ACHIEVEMENTLORE.getLines()));
	private PPBoolean leaderOnly = addComponent(new PPBoolean("leader_only", this, "false", false, 19, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));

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

	public PPBoolean getLeaderOnly() {
		return leaderOnly;
	}

	public Boolean getLeaderOnly(Player parser) {
		return leaderOnly.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Achievement achievementType = getAchievementType(leader);
		Boolean leaderOnly = getLeaderOnly(leader);
		for (Player player : PCUser.getOnlinePlayers(quest.getUsers(leaderOnly ? Utils.asList(QuestUserRole.LEADER) : null))) {
			if (!player.hasAchievement(achievementType)) {
				player.awardAchievement(achievementType);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
