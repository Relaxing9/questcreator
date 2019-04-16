package com.guillaumevdn.questcreator.module.pool.timeframe;

public class Period {

	// base
	private long start, duration;

	public Period(long start, long duration) {
		this.start = start;
		this.duration = duration;
	}

	// get
	public long getStart() {
		return start;
	}

	public long getDuration() {
		return duration;
	}

	// overriden methods
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (duration ^ (duration >>> 32));
		result = prime * result + (int) (start ^ (start >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof Period)) return false;
		Period other = (Period) obj;
		return start == other.start && duration == other.duration;
	}

	public boolean isStartClose(Period other) {
		return Math.abs(start - other.start) < 100L;// 100 millis tolerance
	}

	@Override
	public String toString() {
		return "Period{start=" + start + ",duration=" + duration + "}";
	}

}
