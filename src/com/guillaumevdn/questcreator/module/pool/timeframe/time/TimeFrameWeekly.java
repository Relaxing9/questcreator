package com.guillaumevdn.questcreator.module.pool.timeframe.time;

import java.util.Calendar;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.util.WeekDay;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrameType;

public class TimeFrameWeekly extends TimeFrame {

	// base
	public TimeFrameWeekly(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, TimeFrameType.WEEKLY, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public Period getPeriod(int delta, Player parser) {
		// get current period start
		Calendar calendar = GCore.inst().getCalendarInstance();
		long day = (long) WeekDay.getCurrent().ordinal();
		long hour = (long) calendar.get(Calendar.HOUR_OF_DAY);
		long minute = (long) calendar.get(Calendar.MINUTE);
		long second = (long) calendar.get(Calendar.SECOND);
		long millis = (long) calendar.get(Calendar.MILLISECOND);
		long start = System.currentTimeMillis() - day * DAY_MILLIS - hour * HOUR_MILLIS - minute * MINUTE_MILLIS - second * SECOND_MILLIS - millis;
		// alter period so it fits the delta
		if (delta > 0) {
			for (int i = 0; i < delta; ++i) {
				start += WEEK_MILLIS;
			}
		} else if (delta < 0) {
			for (int i = delta; i > 0; ++i) {
				start -= WEEK_MILLIS;
			}
		}
		// done
		return new Period(start, WEEK_MILLIS);
	}

}
