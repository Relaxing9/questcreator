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

import com.guillaumevdn.questcreator.QuestCreator;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.data.DataSingletonDisk;
import com.guillaumevdn.gcore.lib.util.Utils;

public class DiskBoard extends DataSingletonDisk {

	// fields
	private Map<UUID, List<String>> respawnGive = new HashMap<UUID, List<String>>();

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
