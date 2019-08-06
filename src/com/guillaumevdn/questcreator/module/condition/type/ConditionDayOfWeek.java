package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.util.WeekDay;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ConditionDayOfWeek extends Condition {

	// base
	private PPEnum<WeekDay> startDay = addComponent(new PPEnum<WeekDay>("start_day", this, "MONDAY", WeekDay.class, "week day", false, 9, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTDAYLORE.getLines()));
	private PPEnum<WeekDay> endDay = addComponent(new PPEnum<WeekDay>("end_day", this, "FRIDAY", WeekDay.class, "week day", false, 10, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDDAYLORE.getLines()));

	public ConditionDayOfWeek(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.DAY_OF_WEEK, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<WeekDay> getStartDay() {
		return startDay;
	}

	public WeekDay getStartDay(Player parser) {
		return startDay.getParsedValue(parser);
	}

	public PPEnum<WeekDay> getEndDay() {
		return endDay;
	}

	public WeekDay getEndDay(Player parser) {
		return endDay.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		// get days
		WeekDay now = WeekDay.getCurrent();
		WeekDay start = getStartDay(parser);
		WeekDay end = getEndDay(parser);
		// start is before end
		if (start.ordinal() <= end.ordinal()) {
			return now.ordinal() >= start.ordinal() && now.ordinal() <= end.ordinal();
		}
		// end is before start
		else {
			return now.ordinal() >= start.ordinal() || now.ordinal() <= end.ordinal();
		}
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

}
