package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ConditionQuestPoints extends Condition {

	// base
	private PPString pointsCategory = addComponent(new PPString("points_category", this, null, true, 9, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_POINTSCATEGORYLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 10, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, null, Integer.MIN_VALUE, Integer.MAX_VALUE, true, 11, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE.getLines()));

	public ConditionQuestPoints(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.QUEST_POINTS, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getPointsCategory() {
		return pointsCategory;
	}

	public String getPointsCategory(Player parser) {
		return pointsCategory.getParsedValue(parser);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public PPInteger getValue() {
		return value;
	}

	public Integer getValue(Player parser) {
		return value.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		// settings
		String category = getPointsCategory(parser).toLowerCase();
		Operation operation = getOperation(parser);
		Integer value = getValue(parser);
		if (category == null || operation == null || value == null) return false;
		// check
		String statName = "questcreator_points_" + category;
		UserInfo user = new UserInfo(player);
		int current = GCore.inst().getData().getStatistics().get(statName, user);
		if (operation.equals(Operation.EQUALS)) {
			return current == value;
		} else if (operation.equals(Operation.DIFFERENT)) {
			return current != value;
		} else if (operation.equals(Operation.LESS_THAN)) {
			return current < value;
		} else if (operation.equals(Operation.LESS_OR_EQUALS)) {
			return current <= value;
		} else if (operation.equals(Operation.MORE_OR_EQUALS)) {
			return current >= value;
		} else if (operation.equals(Operation.MORE_THAN)) {
			return current > value;
		}
		// ??
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		// settings
		String category = getPointsCategory(parser).toLowerCase();
		Operation operation = getOperation(parser);
		Integer value = getValue(parser);
		if (category == null || operation == null || value == null) return;
		// check
		String statName = "questcreator_points_" + category;
		UserInfo user = new UserInfo(player);
		if (operation.equals(Operation.EQUALS)) {
			GCore.inst().getData().getStatistics().set(statName, user, 0);
		} else if (operation.equals(Operation.DIFFERENT)) {
			QuestCreator.inst().error("Can't take condition 'quest points " + category + " " + operation.toString() + " " + value + "' (not supported for this operation) ; player " + player.getName() + ", quest " + quest.getModelId());
		} else if (operation.equals(Operation.LESS_THAN)) {
			QuestCreator.inst().error("Can't take condition 'quest points " + category + " " + operation.toString() + " " + value + "' (not supported for this operation) ; player " + player.getName() + ", quest " + quest.getModelId());
		} else if (operation.equals(Operation.LESS_OR_EQUALS)) {
			QuestCreator.inst().error("Can't take condition 'quest points " + category + " " + operation.toString() + " " + value + "' (not supported for this operation) ; player " + player.getName() + ", quest " + quest.getModelId());
		} else if (operation.equals(Operation.MORE_OR_EQUALS)) {
			GCore.inst().getData().getStatistics().add(statName, user, -value);
		} else if (operation.equals(Operation.MORE_THAN)) {
			GCore.inst().getData().getStatistics().add(statName, user, -value);
		}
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
