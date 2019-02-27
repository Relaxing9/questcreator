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
import us.eunoians.mcrpg.api.events.mcrpg.McRPGPlayerLevelChangeEvent;

public class ObjectPlayerMcRPGLevelGain extends AbstractEventQuestObject<McRPGPlayerLevelChangeEvent > {

	// base
	public ObjectPlayerMcRPGLevelGain(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMcRPG().OBJECT_PLAYER_MCRPG_LEVEL_GAIN, McRPGPlayerLevelChangeEvent .class);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, McRPGPlayerLevelChangeEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		String skillName = getSettingString("skill_name").getParsed(quest.getLeader().getPlayer());
		if (event.getNextLevel() > event.getPreviousLevel() && loc.isValid(player, player.getLocation()) && event.getSkillLeveled().getName().equalsIgnoreCase(skillName)) {
			progress.alterCurrent((double) event.getNextLevel() - event.getPreviousLevel());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
