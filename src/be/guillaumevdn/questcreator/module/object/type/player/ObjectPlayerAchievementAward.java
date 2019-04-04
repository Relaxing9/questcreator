package be.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.Achievement;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerAchievementAwardedEvent;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.EventObject;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;

public class ObjectPlayerAchievementAward extends EventObject<PlayerAchievementAwardedEvent> {

	// base
	private PPEnum<Achievement> achievementType = addComponent(new PPEnum<Achievement>("achievement_type", this, null, Achievement.class, "achievement type", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_TYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerAchievementAward(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_ACHIEVEMENT_AWARD, PlayerAchievementAwardedEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<Achievement> getAchievementType() {
		return achievementType;
	}

	public Achievement getAchievementType(Player parser) {
		return achievementType.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerAchievementAwardedEvent event, Player player) {
		Achievement type = getAchievementType(quest.getLeader().toPlayer());
		if (type == null) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		} else if (event.getAchievement().equals(type)) {
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		return CallResult.NONE;
	}

}
