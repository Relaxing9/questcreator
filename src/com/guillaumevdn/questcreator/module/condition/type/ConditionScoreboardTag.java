package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ConditionScoreboardTag extends Condition {

	// base
	private PPString tagName = addComponent(new PPString("objective_name", this, null, true, 9, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SCOREBOARDTAGNAMELORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 11, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));

	public ConditionScoreboardTag(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.SCOREBOARD_TAG, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getTagName() {
		return tagName;
	}

	public String getTag(Player parser) {
		return tagName.getParsedValue(parser);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		// settings
		String tagName = getTag(parser);
		Operation operation = getOperation(player);
		if (tagName == null || operation == null) return false;
		// check
		if (operation.equals(Operation.HAS)) {
			return player.getScoreboardTags() != null && Utils.anElementContainsIgnoreCase(player.getScoreboardTags(), tagName);
		} else if (operation.equals(Operation.HAS_NOT)) {
			return player.getScoreboardTags() == null || !Utils.anElementContainsIgnoreCase(player.getScoreboardTags(), tagName);
		}
		// error
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		// settings
		String tagName = getTag(parser);
		Operation operation = getOperation(player);
		if (tagName == null || operation == null) return;
		// check
		if (operation.equals(Operation.HAS)) {
			player.removeScoreboardTag(tagName);
		} else if (operation.equals(Operation.HAS_NOT)) {
			player.addScoreboardTag(tagName);
		}
	}

	public static enum Operation {
		HAS,
		HAS_NOT
	}

}
