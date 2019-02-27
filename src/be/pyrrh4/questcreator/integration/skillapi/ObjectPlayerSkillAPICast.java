package be.pyrrh4.questcreator.integration.skillapi;

import org.bukkit.entity.Player;

import com.sucy.skill.api.event.PlayerCastSkillEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerSkillAPICast extends AbstractEventQuestObject<PlayerCastSkillEvent> {

	// base
	public ObjectPlayerSkillAPICast(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationSkillAPI().OBJECT_PLAYER_SKILLAPI_CAST, PlayerCastSkillEvent.class);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerCastSkillEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String skillName = getSettingString("skill_name").getParsed(leader);
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid(player, player.getLocation()) && (skillName == null ? true : event.getSkill().getData().getName().equals(skillName))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
