package com.guillaumevdn.questcreator.data.watcher;

import java.util.HashMap;
import java.util.Map;

public class ObjectActionWatcher<K> {

	// base
	private Map<String, Map<K, Long>> last = new HashMap<String, Map<K, Long>>();// LOWER CASE KEY

	public ObjectActionWatcher() {
	}

	// get
	public Map<String, Map<K, Long>> getLast() {
		return last;
	}

	public Map<K, Long> getLast(String objectTypeId) {
		return objectTypeId != null ? last.get(objectTypeId.toLowerCase()) : null;
	}

	public Long getLast(String objectTypeId, K key) {
		Map<K, Long> last = getLast(objectTypeId);
		return last != null ? last.get(key) : null;
	}

	public boolean isOldEnough(String objectTypeId, K key, long delayMillis) {
		Long last = getLast(objectTypeId, key);
		return last != null ? System.currentTimeMillis() - last >= delayMillis : true;
	}

	// set
	public void setLast(String objectTypeId, K key, long lastMillis) {
		if (objectTypeId == null) return;
		Map<K, Long> last = this.last.get(objectTypeId.toLowerCase());
		if (last == null) this.last.put(objectTypeId.toLowerCase(), last = new HashMap<K, Long>());
		last.put(key, lastMillis);
	}

}
