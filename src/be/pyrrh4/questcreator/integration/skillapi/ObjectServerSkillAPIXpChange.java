package be.pyrrh4.questcreator.integration.skillapi;

import org.bukkit.entity.Player;

import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.enums.ExpSource;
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

public class ObjectServerSkillAPIXpChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerSkillAPIXpChange(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationSkillAPI().OBJECT_SERVER_SKILLAPI_XP_CHANGE);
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
						data.getClass(group).giveExp(value, ExpSource.QUEST);
					} else if (operation.equals(Operation.SET)) {
						data.getClass(group).setExp(value);
					} else if (operation.equals(Operation.TAKE)) {
						double newAmount = data.getClass(group).getExp() - value;
						if (newAmount < 0D) newAmount = 0D;
						data.getClass(group).setExp(newAmount);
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
