package be.pyrrh4.questcreator.integration.mcmmo;

import org.bukkit.entity.Player;

import com.gmail.nossr50.events.experience.McMMOPlayerLevelUpEvent ;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerMcMMOLevelGain extends AbstractEventQuestObject<McMMOPlayerLevelUpEvent> {

	// base
	public ObjectPlayerMcMMOLevelGain(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMcMMO().OBJECT_PLAYER_MCMMO_LEVEL_GAIN, McMMOPlayerLevelUpEvent.class);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE.getLines()));
		registerSetting(new SettingDouble("amount", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingDouble("amount").getParsed(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, McMMOPlayerLevelUpEvent  event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		String skillName = getSettingString("skill_name").getParsed(quest.getLeader().getPlayer());
		if (loc.isValid(player, player.getLocation()) && event.getSkill().getName().equalsIgnoreCase(skillName) && event.getLevelsGained() > 0) {
			progress.alterCurrent((double) event.getLevelsGained());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
