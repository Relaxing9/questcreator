package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ConditionVariable extends Condition {

	// base
	private PPBoolean placeholderAPI = addComponent(new PPBoolean("placeholder_api", this, "false", false, 9, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PLACEHOLDERAPILORE.getLines()));
	private PPString variable = addComponent(new PPString("variable", this, null, true, 10, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_VARIABLELORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 11, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPString value = addComponent(new PPString("value", this, null, true, 12, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_VALUELORE.getLines()));

	public ConditionVariable(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.VARIABLE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPBoolean getPlaceholderAPI() {
		return placeholderAPI;
	}

	public Boolean getPlaceholderAPI(Player parser) {
		return placeholderAPI.getParsedValue(parser);
	}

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
	public boolean isValid(Player player, Player parser, Quest quest) {
		// settings
		Boolean placeholderAPI = getPlaceholderAPI(parser);
		String variable = getVariable(parser);
		Operation operation = getOperation(player);
		String value = getValue(parser);
		if (placeholderAPI == null || variable == null || operation == null || value == null) return false;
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
	public void take(Player player, Player parser, Quest quest) {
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
