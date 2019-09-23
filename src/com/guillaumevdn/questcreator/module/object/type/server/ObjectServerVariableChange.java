package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.placeholder.PlaceholderParser;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerVariableChange extends TimerObject {

	// base
	private PPString variable = addComponent(new PPString("variable", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VARIABLELORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "ADD", Operation.class, "operation", false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPString value = addComponent(new PPString("value", this, null, true, SETTINGS_SLOT_START + 2, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE.getLines()));

	public ObjectServerVariableChange(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_VARIABLE_CHANGE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getVariable() {
		return variable;
	}

	public String getVariable(Player parser) {
		return variable.getParsedValue(parser);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public PPString getValue() {
		return value;
	}

	public String getValue(Player parser) {
		return value.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(final Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// set
		Player leader = quest.getLeader().toPlayer();
		final String variable = getVariable(leader);
		final Operation operation = getOperation(leader);
		final String value = PlaceholderParser.parseAll(leader, getValue(leader));
		for (UserInfo info : affectedUsers) {
			final QCUser user = QCUser.get(info);
			// online
			if (user != null) {
				processVariable(user, variable, operation, value, quest);
			}
			// pull
			else {
				QuestCreator.inst().getData().getUsers().loadUser(info, new Callback() {
					@Override
					public void callback() {
						processVariable(user, variable, operation, value, quest);
					}
				});
			}
		}
		// return
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

	private void processVariable(QCUser user, String variable, Operation operation, String value, Quest quest) {
		if (operation.equals(Operation.SET)) {
			user.setVariable(variable, value);
		} else if (operation.equals(Operation.ADD)) {
			user.setVariable(variable, user.getVariables().contains(variable) ? user.getVariable(variable) : "".concat(value));
		} else if (operation.equals(Operation.TAKE)) {
			user.setVariable(variable, user.getVariable(variable).replace(value, ""));
		} else if (operation.equals(Operation.ADD_NUMBER)) {
			String current = user.getVariable(variable);
			if (!Utils.isInteger(current)) {
				logError("Trying to add number to variable '" + variable + "' but its current value isn't numerical ('" + current + "' + '" + value + "') (quest " + quest.getModel().getId() + ", object " + getId() + ", player " + user.getInfo().toOfflinePlayer().getName() + ")");
				return;
			}
			user.setVariable(variable, String.valueOf(Integer.parseInt(current) + Integer.parseInt(value)));
		} else if (operation.equals(Operation.TAKE_NUMBER)) {
			String current = user.getVariable(variable);
			if (!Utils.isInteger(current)) {
				logError("Trying to take number to variable '" + variable + "' but its current value isn't numerical ('" + current + "' + '" + value + "') (quest " + quest.getModel().getId() + ", object " + getId() + ", player " + user.getInfo().toOfflinePlayer().getName() + ")");
				return;
			}
			user.setVariable(variable, String.valueOf(Integer.parseInt(current) - Integer.parseInt(value)));
		}
	}

	// operation
	public static enum Operation {
		SET, ADD, TAKE, ADD_NUMBER, TAKE_NUMBER;
	}

}
