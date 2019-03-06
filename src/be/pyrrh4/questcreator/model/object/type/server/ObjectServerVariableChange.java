package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.placeholder.PlaceholderParser;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerVariableChange extends TimerObject {

	// base
	private PPString variable = addComponent(new PPString("variable", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VARIABLELORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "ADD", Operation.class, "operation", false, 19, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPString value = addComponent(new PPString("value", this, null, true, 20, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE.getLines()));
	private PPBoolean leaderOnly = addComponent(new PPBoolean("leader_only", this, "true", false, 21, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_LEADERONLYLORE.getLines()));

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

	public PPBoolean getLeaderOnly() {
		return leaderOnly;
	}

	public Boolean getLeaderOnly(Player parser) {
		return leaderOnly.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// set
		Player leader = quest.getLeader().getPlayer();
		String variable = getVariable(leader);
		Operation operation = getOperation(leader);
		String value = getValue(leader);
		Boolean leaderOnly = getLeaderOnly(leader);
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
