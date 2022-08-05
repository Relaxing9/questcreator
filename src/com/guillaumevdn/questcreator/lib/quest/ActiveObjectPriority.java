package com.guillaumevdn.questcreator.lib.quest;

/**
 * @author GuillaumeVDN
 */
public class ActiveObjectPriority implements Comparable<ActiveObjectPriority> {

	private long time;
	private int priority;

	public ActiveObjectPriority(long time, int priority) {
		this.time = time;
		this.priority = priority;
	}

	// ----- get
	public long getTime() {
		return time;
	}

	public int getPriority() {
		return priority;
	}

	// ----- compare
	@Override
	public int compareTo(ActiveObjectPriority other) {
		int prior = -Integer.compare(priority, other.priority);
		return prior != 0 ? prior : Long.compare(time, other.time);
	}

	// ----- static
	public static ActiveObjectPriority of(long time, int priority) {
		return new ActiveObjectPriority(time, priority);
	}

}
