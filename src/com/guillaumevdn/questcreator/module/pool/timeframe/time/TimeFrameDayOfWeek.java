package com.guillaumevdn.questcreator.module.pool.timeframe.time;

import java.util.Calendar;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.util.WeekDay;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrameType;

public class TimeFrameDayOfWeek extends TimeFrame {

	// base
	private PPEnum<WeekDay> startDay = addComponent(new PPEnum<WeekDay>("start_day", this, "MONDAY", WeekDay.class, "week day", false, 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TIMESTARTDAYLORE.getLines()));
	private PPEnum<WeekDay> endDay = addComponent(new PPEnum<WeekDay>("end_day", this, "FRIDAY", WeekDay.class, "week day", false, 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TIMEENDDAYLORE.getLines()));

	public TimeFrameDayOfWeek(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, TimeFrameType.DAY_OF_WEEK, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
	public Period getPeriod(int delta, Player parser) {
		// get days
		WeekDay now = WeekDay.getCurrent();
		WeekDay startDay = getStartDay(parser);
		WeekDay endDay = getEndDay(parser);
		// not in those days
		if (startDay.ordinal() < endDay.ordinal()) {
			if (now.ordinal() < startDay.ordinal() || now.ordinal() > endDay.ordinal()) {
				return null;
			}
		} else {
			if (now.ordinal() < startDay.ordinal() && now.ordinal() > endDay.ordinal()) {
				return null;
			}
		}
		// get current day start
		Calendar calendar = GCore.inst().getCalendarInstance();
		long hour = (long) calendar.get(Calendar.HOUR_OF_DAY);
		long minute = (long) calendar.get(Calendar.MINUTE);
		long second = (long) calendar.get(Calendar.SECOND);
		long millis = (long) calendar.get(Calendar.MILLISECOND);
		long start = System.currentTimeMillis() - hour * HOUR_MILLIS - minute * MINUTE_MILLIS - second * SECOND_MILLIS - millis;
		// get it back to the first day of the period
		int ordinal = now.ordinal();
		while (ordinal != startDay.ordinal()) {
			start -= DAY_MILLIS;
			if (--ordinal < 0) ordinal = WeekDay.values().length - 1;
		}
		// alter period so it fits the delta
		if (delta != 0) {
			start += WEEK_MILLIS * delta;
		}
		// calculate duration
		long duration;
		if (startDay.ordinal() <= endDay.ordinal()) {
			duration = DAY_MILLIS * (long) (endDay.ordinal() - startDay.ordinal() + 1);
		} else {
			duration = DAY_MILLIS * (long) (8 + endDay.ordinal() - startDay.ordinal());
		}
		// done
		return new Period(start, duration);
	}

}
