package com.guillaumevdn.questcreator.module.pool;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.guillaumevdn.questcreator.module.pool.timeframe.Period;

public class PoolHistory {

	// base
	private String poolId;
	private Map<String, List<Period>> timeFramePeriods = new HashMap<String, List<Period>>();// LOWER-CASE KEY

	public PoolHistory(String poolId) {
		this.poolId = poolId;
	}

	// get
	public String getPoolId() {
		return poolId;
	}

	public Map<String, List<Period>> getTimeFramePeriods() {
		return timeFramePeriods;
	}

	public List<Period> getTimeFramePeriods(String timeFrameId) {
		if (timeFrameId == null) return null;
		return timeFramePeriods.get(timeFrameId.toLowerCase());
	}

	public boolean hasTimeFramePeriod(String timeFrameId, Period period) {
		List<Period> periods = getTimeFramePeriods(timeFrameId);
		return periods != null ? periods.contains(period) : false;
	}

	// set
	public void addTimeFramePeriod(String timeFrameId, Period period) {
		if (timeFrameId == null || period == null) return;
		List<Period> periods = timeFramePeriods.get(timeFrameId.toLowerCase());
		if (periods == null) timeFramePeriods.put(timeFrameId.toLowerCase(), periods = new ArrayList<Period>());
		periods.remove(period);
		periods.add(period);
	}

}
