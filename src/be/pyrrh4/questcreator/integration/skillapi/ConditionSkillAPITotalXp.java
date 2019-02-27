package be.pyrrh4.questcreator.integration.skillapi;

import org.bukkit.entity.Player;

import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.player.PlayerData;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;

public class ConditionSkillAPITotalXp extends Condition {

	// base
	public ConditionSkillAPITotalXp(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationSkillAPI().CONDITION_SKILLAPI_TOTALXP);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "EQUALS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingInteger("value", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		String skillName = getSettingString("skill_name").getParsed(parsingPlayer);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
		Integer value = getSettingInteger("value").getParsed(parsingPlayer);
		PlayerData data = SkillAPI.getPlayerData(player);
		if (SkillAPI.getClasses().containsKey(skillName) && data.hasClass(SkillAPI.getClasses().get(skillName).getGroup())) {
			if (operation.equals(Operation.EQUALS)) {
				return data.getClass(skillName).getTotalExp() == value;
			} else if (operation.equals(Operation.DIFFERENT)) {
				return data.getClass(skillName).getTotalExp() == value ? false : true;
			} else if (operation.equals(Operation.AT_LEAST)) {
				return data.getClass(skillName).getTotalExp() >= value;
			} else if (operation.equals(Operation.LESS_THAN)) {
				return data.getClass(skillName).getTotalExp() < value;
			}
		}
		return false;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
	}

	// type
	public static enum Operation {

		EQUALS,
		DIFFERENT,
		AT_LEAST,
		LESS_THAN,

	}

}
