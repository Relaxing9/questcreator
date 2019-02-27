package be.pyrrh4.questcreator.integration.mcmmo;

import org.bukkit.entity.Player;

import com.gmail.nossr50.api.ExperienceAPI;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;

public class ConditionMCMMOXp extends Condition {

	// base
	public ConditionMCMMOXp(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMcMMO().CONDITION_MCMMO_XP);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "EQUALS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingInteger("value", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		String skillName = getSettingString("skill_name").getParsed(parsingPlayer);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
		Integer value = getSettingInteger("value").getParsed(parsingPlayer);
		if (operation.equals(Operation.EQUALS)) {
			return ExperienceAPI.getXP(player, skillName) == value;
		} else if (operation.equals(Operation.DIFFERENT)) {
			return ExperienceAPI.getXP(player, skillName) == value ? false : true;
		} else if (operation.equals(Operation.AT_LEAST)) {
			return ExperienceAPI.getXP(player, skillName) >= value;
		} else if (operation.equals(Operation.LESS_THAN)) {
			return ExperienceAPI.getXP(player, skillName) < value;
		}
		return false;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		// TODO : take (for other conditions as well)
	}

	// type
	public static enum Operation {

		EQUALS,
		DIFFERENT,
		AT_LEAST,
		LESS_THAN,

	}

}
