package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.QuestHistoryElement;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPModel;

public class ConditionQuestCompletedTime extends Condition {

	// base
	private PPModel quest = addComponent(new PPModel("quest", this, null, true, 9, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE.getLines()));
	private PPInteger maxDelay = addComponent(new PPInteger("max_delay", this, "1", 0, Integer.MAX_VALUE, false, 10, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_MAXDELAYLORE.getLines()));

	public ConditionQuestCompletedTime(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.QUEST_COMPLETED_TIME, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPModel getQuest() {
		return quest;
	}

	public Model getQuest(Player parser) {
		return quest.getParsedValue(parser);
	}

	public PPInteger getMaxDelay() {
		return maxDelay;
	}

	public Integer getMaxDelay(Player parser) {
		return maxDelay.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest q) {
		Model quest = getQuest(parser);
		Integer maxDelay = getMaxDelay(parser);
		if (quest == null || maxDelay == null) return false;
		QuestHistoryElement last = QCUser.get(player).getLastQuestHistory(quest.getId());
		return last == null ? false : last.getEnded() > System.currentTimeMillis() - Utils.getSecondsInMillis(maxDelay);
	}

	@Override
	public void take(Player player, Player parser, Quest q) {
		Model quest = getQuest(parser);
		if (quest == null) return;
		QCUser.get(player).removeQuestHistory(quest.getId(), 1, true, true);// TODO : take maxDelay into consideration
	}

}
