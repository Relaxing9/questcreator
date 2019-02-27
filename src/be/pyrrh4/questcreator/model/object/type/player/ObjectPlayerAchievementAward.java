package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.Achievement;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerAchievementAwardedEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;


public class ObjectPlayerAchievementAward extends AbstractEventQuestObject<PlayerAchievementAwardedEvent> {

	// base
	public ObjectPlayerAchievementAward(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_ACHIEVEMENT_AWARD, PlayerAchievementAwardedEvent.class);
		registerSetting(new SettingEnum<Achievement>("achievement_type", null, false, Achievement.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_TYPELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerAchievementAwardedEvent event, Player player) {
		Achievement type = getSettingEnum("achievement_type", Achievement.class).getParsed(quest.getLeader().getPlayer());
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
