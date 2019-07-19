package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.data.DataSingletonDisk;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.watcher.ObjectActionWatcher;

public class DiskBoard extends DataSingletonDisk {

	// fields
	private Map<UUID, List<String>> respawnGive = new HashMap<UUID, List<String>>();
	private Map<UUID, Map<String, ObjectActionWatcher<?>>> objectActionWatchers = new HashMap<UUID, Map<String, ObjectActionWatcher<?>>>();// TODO : save this on disk ?

	// methods
	public Map<UUID, List<String>> getRespawnGive() {
		return Collections.unmodifiableMap(respawnGive);
	}

	public List<String> getRespawnGive(Player player) {
		return Collections.unmodifiableList(respawnGive.containsKey(player.getUniqueId()) ? respawnGive.get(player.getUniqueId()) : new ArrayList<String>());
	}

	public void clearRespawnGive(Player player) {
		if (respawnGive.containsKey(player.getUniqueId())) {
			respawnGive.remove(player.getUniqueId());
			pushAsync();
		}
	}

	public void addRespawnGive(Player player, ItemStack item) {
		if (!respawnGive.containsKey(player.getUniqueId())) {
			respawnGive.put(player.getUniqueId(), new ArrayList<String>());
		}
		respawnGive.get(player.getUniqueId()).add(Utils.serializeItem(item));
		pushAsync();
	}

	public <K> ObjectActionWatcher<K> getObjectActionWatcher(UUID player, Class<K> clazz) {
		Map<String, ObjectActionWatcher<?>> map = objectActionWatchers.get(player);
		return map != null ? (ObjectActionWatcher<K>) map.get(clazz.getSimpleName()) : null;
	}

	public <K> void updateObjectActionWatcher(UUID player, Class<K> clazz, ObjectActionWatcher<K> watcher) {
		if (watcher == null) {
			Map<String, ObjectActionWatcher<?>> map = objectActionWatchers.get(player);
			if (map != null && map.containsKey(clazz.getSimpleName())) {
				map.remove(clazz.getSimpleName());
				if (map.isEmpty()) objectActionWatchers.remove(player);
				pushAsync();
			}
		} else {
			Map<String, ObjectActionWatcher<?>> map = objectActionWatchers.get(player);
			if (map == null) {
				map = new HashMap<String, ObjectActionWatcher<?>>();
			}
			map.put(clazz.getSimpleName(), watcher);
			objectActionWatchers.put(player, map);
			pushAsync();
		}
	}

	// json
	@Override
	public QCDataManager getDataManager() {
		return QuestCreator.inst().getData();
	}

	private static final class JsonData {
		private final Map<UUID, List<String>> respawnGive;
		public JsonData(DiskBoard board) {
			this.respawnGive = board.respawnGive;
		}
	}

	@Override
	protected final File getJsonFile() {
		return new File(GCore.inst().getDataRootFolder() + "/questcreator_board.json");
	}

	@Override
	protected final void jsonPull() {
		File file = getJsonFile();
		if (file.exists()) {
			JsonData data = Utils.loadFromGson(JsonData.class, file, true, QuestCreator.GSON);
			this.respawnGive.putAll(data.respawnGive);
		}
	}

	@Override
	protected final void jsonPush() {
		Utils.saveToGson(new JsonData(this), getJsonFile(), QuestCreator.GSON);
	}

	@Override
	protected final void jsonDelete() {
		File file = getJsonFile();
		if (file.exists()) {
			file.delete();
		}
	}

}
