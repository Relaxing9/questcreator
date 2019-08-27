package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ConditionXpLevel extends Condition {

	// base
	private PPInteger level = addComponent(new PPInteger("level", this, "1", 0, Integer.MAX_VALUE, false, 9, EditorGUI.ICON_NUMBER_LEVEL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_XPLEVELLORE.getLines()));

	public ConditionXpLevel(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.XP_LEVEL, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getLevel() {
		return level;
	}

	public Integer getLevel(Player parser) {
		return level.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		Integer level = getLevel(parser);
		return level == null ? false : player.getLevel() >= level;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		Integer level = getLevel(parser);
		if (level == null) return;
		player.setLevel(player.getLevel() - level);
	}

}
