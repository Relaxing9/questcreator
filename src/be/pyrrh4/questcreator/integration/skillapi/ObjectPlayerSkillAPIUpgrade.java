package be.pyrrh4.questcreator.integration.skillapi;

import org.bukkit.entity.Player;

import com.sucy.skill.api.event.PlayerSkillUpgradeEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerSkillAPIUpgrade extends AbstractEventQuestObject<PlayerSkillUpgradeEvent> {

	// base
	public ObjectPlayerSkillAPIUpgrade(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationSkillAPI().OBJECT_PLAYER_SKILLAPI_UPGRADE, PlayerSkillUpgradeEvent.class);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerSkillUpgradeEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String skillName = getSettingString("skill_name").getParsed(leader);
		LocationSetting loc = getLoadSetting("location");
		if (loc.isValid(player, player.getLocation()) && (skillName == null ? true : event.getUpgradedSkill().getData().getName().equals(skillName))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
