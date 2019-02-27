package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.parseable.placeholder.PlaceholderParser;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerVariableChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerVariableChange(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_VARIABLE_CHANGE, LocationSetting.Need.USELESS);
		registerSetting(new SettingString("variable", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VARIABLELORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "ADD", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingString("value", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE.getLines()));
		registerSetting(new SettingBoolean("leader_only", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_LEADERONLYLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// set
		Player leader = quest.getLeader().getPlayer();
		String variable = getSettingString("variable").getParsed(leader);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		String value = getSettingString("value").getParsed(leader);
		Boolean leaderOnly = getSettingBoolean("leader_only").getParsed(leader);
		for (PCUser pcUser : quest.getUsers(leaderOnly ? Utils.asList(QuestUserRole.LEADER) : Utils.emptyList(QuestUserRole.class))) {
			// parse value
			String parsed = PlaceholderParser.parseAll(pcUser.getPlayer(), value);
			// save it
			QCUser user = QCUser.get(pcUser);
			if (operation.equals(Operation.SET)) {
				user.setVariable(variable, parsed);
			} else if (operation.equals(Operation.ADD)) {
				user.setVariable(variable, user.getVariables().contains(variable) ? user.getVariable(variable) : "".concat(parsed));
			} else if (operation.equals(Operation.TAKE)) {
				user.setVariable(variable, user.getVariable(variable).replace(parsed, ""));
			} else if (operation.equals(Operation.ADD_NUMBER)) {
				String current = user.getVariable(variable);
				if (!Utils.isInteger(current)) {
					logError("Trying to add number to variable '" + variable + "' but its current value isn't numerical ('" + current + "' + '" + parsed + "') (quest " + quest.getModel().getId() + ", object " + getId() + ")");
					return CallResult.NONE;
				}
				user.setVariable(variable, String.valueOf(Integer.parseInt(current) + Integer.parseInt(parsed)));
			} else if (operation.equals(Operation.TAKE_NUMBER)) {
				String current = user.getVariable(variable);
				if (!Utils.isInteger(current)) {
					logError("Trying to take number to variable '" + variable + "' but its current value isn't numerical ('" + current + "' + '" + parsed + "') (quest " + quest.getModel().getId() + ", object " + getId() + ")");
					return CallResult.NONE;
				}
				user.setVariable(variable, String.valueOf(Integer.parseInt(current) - Integer.parseInt(parsed)));
			}
		}
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		SET, ADD, TAKE, ADD_NUMBER, TAKE_NUMBER;
	}

}
