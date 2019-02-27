package be.pyrrh4.questcreator.integration.mcrpg;

import org.bukkit.entity.Player;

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
import us.eunoians.mcrpg.api.events.mcrpg.AbilityUpgradeEvent;

public class ObjectPlayerMcRPGAbilityUpgrade extends AbstractEventQuestObject<AbilityUpgradeEvent> {

	// base
	public ObjectPlayerMcRPGAbilityUpgrade(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMcRPG().OBJECT_PLAYER_MCRPG_ABILITY_UPGRADE, AbilityUpgradeEvent.class);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, AbilityUpgradeEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		String skillName = getSettingString("skill_name").getParsed(quest.getLeader().getPlayer());
		if (loc.isValid(player, player.getLocation()) && event.getAbilityUpgrading().getGenericAbility().getSkill().equalsIgnoreCase(skillName)) {
			progress.alterCurrent(1);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
