package com.guillaumevdn.questcreator.module.pool.timeframe.time;

import java.util.Calendar;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrameType;

public class TimeFrameMonthly extends TimeFrame {

	// base
	public TimeFrameMonthly(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, TimeFrameType.MONTHLY, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// methods
	@Override
	public Period getPeriod(int delta, Player parser) {
		// get current period start
		Calendar calendar = GCore.inst().getCalendarInstance();
		long day = (long) calendar.get(Calendar.DAY_OF_MONTH);
		long hour = (long) calendar.get(Calendar.HOUR_OF_DAY);
		long minute = (long) calendar.get(Calendar.MINUTE);
		long second = (long) calendar.get(Calendar.SECOND);
		long millis = (long) calendar.get(Calendar.MILLISECOND);
		long start = System.currentTimeMillis() - day * DAY_MILLIS - hour * HOUR_MILLIS - minute * MINUTE_MILLIS - second * SECOND_MILLIS - millis;
		// alter period so it fits the delta
		int year = calendar.get(Calendar.YEAR);
		int month = calendar.get(Calendar.MONTH);
		if (delta > 0) {
			for (int i = 0; i < delta; ++i) {
				if (++month > 11) {
					month = 0;
					++year;
				}
				start += ((long) Utils.getDaysInMonth(month, year)) * DAY_MILLIS;
			}
		} else if (delta < 0) {
			for (int i = delta; i > 0; ++i) {
				if (--month < 0) {
					month = 11;
					--year;
				}
				start -= ((long) Utils.getDaysInMonth(month, year)) * DAY_MILLIS;
			}
		}
		// done
		return new Period(start, WEEK_MILLIS);
	}

}
