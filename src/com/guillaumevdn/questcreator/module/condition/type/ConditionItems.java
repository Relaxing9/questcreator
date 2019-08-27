package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.list.LPItem;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ConditionItems extends Condition {

	// base
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "HAS", Operation.class, "operation", false, 9, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private LPItem items = addComponent(new LPItem("items", this, true, 10, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ITEMSLORE.getLines()));

	public ConditionItems(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.ITEMS, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public LPItem getItems() {
		return items;
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		Operation operation = getOperation(parser);
		if (operation == null) return false;
		boolean contains = items.contains(player, parser, items.getElements().size());
		return operation.equals(Operation.HAS) ? contains : (operation.equals(Operation.HAS_NOT) ? !contains : false);
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		items.take(player, parser, true, items.getElements().size());
	}

	// operation
	public static enum Operation {
		HAS, HAS_NOT;
	}

}
