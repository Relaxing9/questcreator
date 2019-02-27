package be.pyrrh4.questcreator.integration.skillapi;

import org.bukkit.entity.Player;

import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.player.PlayerData;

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

public class ObjectServerSkillAPIPointsChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerSkillAPIPointsChange(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationSkillAPI().OBJECT_SERVER_SKILLAPI_POINTS_CHANGE);
		registerSetting(new SettingString("class_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "ADD", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingInteger("value", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		String className = getSettingString("class_name").getParsed(leader);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		Integer value = getSettingInteger("value").getParsed(leader);
		if (SkillAPI.getClasses().containsKey(className)) {
			String group = SkillAPI.getClasses().get(className).getGroup();
			for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
				PlayerData data = SkillAPI.getPlayerData(pl);
				if (data.hasClass(group)) {
					if (operation.equals(Operation.ADD)) {
						data.getClass(group).givePoints(value);
					} else if (operation.equals(Operation.SET)) {
						data.getClass(group).setPoints(value);
					} else if (operation.equals(Operation.TAKE)) {
						int newAmount = data.getClass(group).getPoints() - value;
						if (newAmount < 0) newAmount = 0;
						data.getClass(group).setPoints(newAmount);
					}
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		ADD, SET, TAKE;
	}

}
