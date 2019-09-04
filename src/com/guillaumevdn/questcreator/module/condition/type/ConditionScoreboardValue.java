package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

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

public class ConditionScoreboardValue extends Condition {

	// base
	private PPString objectiveName = addComponent(new PPString("objective_name", this, null, true, 9, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDOBJECTIVENAMELORE.getLines()));
	private PPString scoreName = addComponent(new PPString("score_name", this, null, true, 10, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDOBJECTIVESCORENAMELORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 11, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, null, Integer.MIN_VALUE, Integer.MAX_VALUE, true, 12, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_VALUELORE.getLines()));

	public ConditionScoreboardValue(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.SCOREBOARD_VALUE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getObjectiveName() {
		return objectiveName;
	}

	public String getObjectiveName(Player parser) {
		return objectiveName.getParsedValue(parser);
	}

	public PPString getScoreName() {
		return scoreName;
	}

	public String getScoreName(Player parser) {
		return scoreName.getParsedValue(parser);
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
		String objectiveName = getObjectiveName(parser);
		String scoreName = getScoreName(parser);
		Operation operation = getOperation(player);
		Integer value = getValue(parser);
		if (objectiveName == null || scoreName == null || operation == null || value == null) return false;
		// get value
		Scoreboard scoreboard = player.getScoreboard();
		if (scoreboard == null) return false;
		Objective objective = scoreboard.getObjective(objectiveName);
		if (objective == null) return false;
		Score score = objective.getScore(scoreName);
		if (score == null || !score.isScoreSet()) return false;
		int current = score.getScore();
		// check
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
		// error
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		// settings
		String objectiveName = getObjectiveName(parser);
		String scoreName = getScoreName(parser);
		Operation operation = getOperation(player);
		Integer value = getValue(parser);
		if (objectiveName == null || scoreName == null || operation == null || value == null) return;
		// get value
		Scoreboard scoreboard = player.getScoreboard();
		if (scoreboard == null) return;
		Objective objective = scoreboard.getObjective(objectiveName);
		if (objective == null) return;
		Score score = objective.getScore(scoreName);
		if (score == null || !score.isScoreSet()) return;
		// check
		if (operation.equals(Operation.EQUALS)) {
			score.setScore(0);
		} else if (operation.equals(Operation.DIFFERENT)) {
			QuestCreator.inst().error("Can't take condition 'scoreboard value " + objectiveName + " " + scoreName + " " + operation.toString() + " " + value + "' (not supported for this operation) ; player " + player.getName() + ", quest " + quest.getModelId());
		} else if (operation.equals(Operation.LESS_THAN)) {
			QuestCreator.inst().error("Can't take condition 'scoreboard value " + objectiveName + " " + scoreName + " " + operation.toString() + " " + value + "' (not supported for this operation) ; player " + player.getName() + ", quest " + quest.getModelId());
		} else if (operation.equals(Operation.LESS_OR_EQUALS)) {
			QuestCreator.inst().error("Can't take condition 'scoreboard value " + objectiveName + " " + scoreName + " " + operation.toString() + " " + value + "' (not supported for this operation) ; player " + player.getName() + ", quest " + quest.getModelId());
		} else if (operation.equals(Operation.MORE_OR_EQUALS)) {
			score.setScore(score.getScore() - value);
		} else if (operation.equals(Operation.MORE_THAN)) {
			score.setScore(score.getScore() - value);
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
