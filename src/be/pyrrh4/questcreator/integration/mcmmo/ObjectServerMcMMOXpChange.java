package be.pyrrh4.questcreator.integration.mcmmo;

import org.bukkit.entity.Player;

import com.gmail.nossr50.api.ExperienceAPI;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerMcMMOXpChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerMcMMOXpChange(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMcMMO().OBJECT_SERVER_MCMMO_XP_CHANGE);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "ADD_RAW", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingInteger("value", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	
	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		String skillName = getSettingString("skill_name").getParsed(leader);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		Integer value = getSettingInteger("value").getParsed(leader);
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			if (operation.equals(Operation.ADD_RAW)) {
				ExperienceAPI.addRawXP(pl, skillName, value);
			} else if (operation.equals(Operation.ADD_MULTIPLIED)) {
				ExperienceAPI.addMultipliedXP(pl, skillName, Math.round(value));
			} else if (operation.equals(Operation.ADD_MODIFIED)) {
				ExperienceAPI.addModifiedXP(pl, skillName, Math.round(value));
			} else if (operation.equals(Operation.SET)) {
				ExperienceAPI.setXP(pl, skillName, Math.round(value));
			} else if (operation.equals(Operation.TAKE)) {
				ExperienceAPI.removeXP(pl, skillName, Math.round(value));
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		ADD_RAW, ADD_MULTIPLIED, ADD_MODIFIED, SET, TAKE;
	}

}
