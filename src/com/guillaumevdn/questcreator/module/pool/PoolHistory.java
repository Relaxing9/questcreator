package com.guillaumevdn.questcreator.module.pool;

import java.util.HashMap;
import java.util.Map;

import com.guillaumevdn.questcreator.module.pool.timeframe.Period;

public class PoolHistory {

	// base
	private String poolId;
	private Map<String, Period> lastPeriods = new HashMap<String, Period>();// LOWER-CASE KEY

	public PoolHistory(String poolId) {
		this.poolId = poolId;
	}

	// get
	public String getPoolId() {
		return poolId;
	}

	public Map<String, Period> getLastPeriods() {
		return lastPeriods;
	}

	public Period getLastPeriod(String timeFrameId) {
		if (timeFrameId == null) return null;
		return lastPeriods.get(timeFrameId.toLowerCase());
	}

	public boolean isLastPeriod(String timeFrameId, Period period) {
		Period last = getLastPeriod(timeFrameId);
		return last != null ? last.isStartClose(period) : false;
	}

	// set
	public void setLastPeriod(String timeFrameId, Period period) {
		if (timeFrameId == null || period == null) return;
		lastPeriods.put(timeFrameId.toLowerCase(), period);
	}

}
