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

public class ConditionGameTime extends Condition {

	// base
	private PPInteger startTicks = addComponent(new PPInteger("start_ticks", this, "12000", 0, 24000, false, 9, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTTICKSLORE.getLines()));
	private PPInteger endTicks = addComponent(new PPInteger("end_ticks", this, "14000", 0, 24000, false, 10, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDTICKSLORE.getLines()));

	public ConditionGameTime(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.GAME_TIME, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getStartTicks() {
		return startTicks;
	}

	public Integer getStartTicks(Player parser) {
		return startTicks.getParsedValue(parser);
	}

	public PPInteger getEndTicks() {
		return endTicks;
	}

	public Integer getEndTicks(Player parser) {
		return endTicks.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		long now = player.getWorld().getTime();// 0 to 24000
		long start = getStartTicks(parser);
		long end = getEndTicks(parser);
		if (end < start) {// going through 2 mc 'tick days' (end is after start, for example start: 23000 / end: 7000)
			return now >= start || now <= end;
		} else {// during a mc 'tick day' (for example start: 7000 / end: 23000)
			return now >= start && now <= end;
		}
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

}
