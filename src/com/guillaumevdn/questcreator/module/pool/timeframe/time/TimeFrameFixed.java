package com.guillaumevdn.questcreator.module.pool.timeframe.time;

import java.util.Date;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPDate;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrameType;

public class TimeFrameFixed extends TimeFrame {

	// base
	private CPDate startDate = addComponent(new CPDate("start_date", this, true, 1, EditorGUI.ICON_TIME, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_STARTDATELORE.getLines()));
	private CPDate endDate = addComponent(new CPDate("end_date", this, true, 2, EditorGUI.ICON_TIME, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_ENDDATELORE.getLines()));

	public TimeFrameFixed(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, TimeFrameType.FIXED, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPDate getStartDate() {
		return startDate;
	}

	public CPDate getEndDate() {
		return endDate;
	}

	// methods
	@Override
	public Period getPeriod(int delta, Player parser) {
		// has delta
		if (delta != 0) {
			return null;
		}
		// get dates
		Date start = startDate.toDate(parser);
		Date end = endDate.toDate(parser);
		if (start == null || end == null) {
			return null;
		}
		if (end.before(start) || end.equals(start)) {
			if (getLastData() != null) getLastData().log("couldn't get current period, end date is before start date or both dates are equals");
			return null;
		}
		// not in period
		Date now = new Date();
		if (now.before(start) || now.after(end)) {
			return null;
		}
		// in period
		long startMillis = start.getTime();
		return new Period(startMillis, end.getTime() - startMillis);
	}

}
