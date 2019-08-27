package com.guillaumevdn.questcreator.util;

import java.util.HashMap;
import java.util.Map;

import com.guillaumevdn.questcreator.module.object.QObject;

public class ActionWatcher<K> {

	// base
	private Map<QObject, Map<K, Long>> last = new HashMap<QObject, Map<K, Long>>();// LOWER CASE KEY

	public ActionWatcher() {
	}

	// get
	public Map<QObject, Map<K, Long>> getLast() {
		return last;
	}

	public Map<K, Long> getLast(QObject object) {
		return object != null ? last.get(object) : null;
	}

	public Long getLast(QObject object, K key) {
		Map<K, Long> last = getLast(object);
		return last != null ? last.get(key) : null;
	}

	public boolean isOldEnough(QObject object, K key, long delayMillis) {
		Long last = getLast(object, key);
		return last != null ? System.currentTimeMillis() - last >= delayMillis : true;
	}

	// set
	public void setLast(QObject object, K key, long lastMillis) {
		if (object == null) return;
		Map<K, Long> last = this.last.get(object);
		if (last == null) this.last.put(object, last = new HashMap<K, Long>());
		last.put(key, lastMillis);
	}

}
