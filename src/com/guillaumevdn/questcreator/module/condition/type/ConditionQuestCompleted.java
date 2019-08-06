package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPModel;

public class ConditionQuestCompleted extends Condition {

	// base
	private PPModel quest = addComponent(new PPModel("quest", this, null, true, 9, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, 10, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ConditionQuestCompleted(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.QUEST_COMPLETED, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPModel getQuest() {
		return quest;
	}

	public Model getQuest(Player parser) {
		return quest.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest q) {
		Model quest = getQuest(parser);
		Integer amount = getAmount(parser);
		if (quest == null || amount == null) return false;
		return QCUser.get(player).getQuestHistorySize(quest.getId()) >= amount;
	}

	@Override
	public void take(Player player, Player parser, Quest q) {
		Model quest = getQuest(parser);
		Integer amount = getAmount(parser);
		if (quest == null || amount == null) return;
		QCUser.get(player).removeQuestHistory(quest.getId(), amount, false, true);
	}

}
