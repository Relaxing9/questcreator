package be.pyrrh4.questcreator.model.condition.type;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;

public class ConditionVariable extends Condition {

	// base
	public ConditionVariable(Loadable<?> parent, String id) {
		super(parent, id, ConditionType.VARIABLE);
		registerSetting(new SettingBoolean("placeholder_api", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PLACEHOLDERAPILORE.getLines()));
		registerSetting(new SettingString("variable", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_VARIABLELORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "EQUALS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingString("value", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_VALUELORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		// settings
		Boolean placeholderAPI = getSettingBoolean("placeholder_api").getParsed(player);
		String variable = getSettingString("variable").getParsed(player);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(player);
		String value = getSettingString("value").getParsed(player);
		if (placeholderAPI == null || variable == null || operation == null || value == null) {
			return false;
		}

		// check
		String current = placeholderAPI ? Utils.fillPlaceholderAPI(player, variable) : QCUser.get(player).getVariable(variable);
		if (operation.equals(Operation.EQUALS)) {
			if (value.equals(current)) {
				return true;
			}
			return false;
		} else if (operation.equals(Operation.DIFFERENT)) {
			if (value.equals(current)) {
				return false;
			}
			return true;
		} else if (operation.equals(Operation.LESS_THAN)) {
			try {
				double currentD = Double.parseDouble(current), valueD = Double.parseDouble(value);
				return currentD < valueD;
			} catch (NumberFormatException exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Could not check condition 'var " + variable + " " + operation.toString() + " " + value + "' ; invalid numbers (current value : " + current + ", required value = " + value + ")");
			}
		} else if (operation.equals(Operation.LESS_OR_EQUALS)) {
			try {
				double currentD = Double.parseDouble(current), valueD = Double.parseDouble(value);
				return currentD <= valueD;
			} catch (NumberFormatException exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Could not check condition 'var " + variable + " " + operation.toString() + " " + value + "' ; invalid numbers (current value : " + current + ", required value = " + value + ")");
			}
		} else if (operation.equals(Operation.MORE_OR_EQUALS)) {
			try {
				double currentD = Double.parseDouble(current), valueD = Double.parseDouble(value);
				return currentD >= valueD;
			} catch (NumberFormatException exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Could not check condition 'var " + variable + " " + operation.toString() + " " + value + "' ; invalid numbers (current value : " + current + ", required value = " + value + ")");
			}
		} else if (operation.equals(Operation.MORE_THAN)) {
			try {
				double currentD = Double.parseDouble(current), valueD = Double.parseDouble(value);
				return currentD > valueD;
			} catch (NumberFormatException exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Could not check condition 'var " + variable + " " + operation.toString() + " " + value + "' ; invalid numbers (current value : " + current + ", required value = " + value + ")");
			}
		}

		// error
		return false;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		// TODO for QC
	}

	public static enum Operation {
		LESS_THAN,// <
		LESS_OR_EQUALS,// <=
		EQUALS,// ==
		MORE_OR_EQUALS,// >=
		MORE_THAN,// >
		DIFFERENT,// !=
	}

}
