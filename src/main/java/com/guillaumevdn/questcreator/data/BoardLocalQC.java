package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.data.board.BoardConnector;
import com.guillaumevdn.gcore.lib.data.board.BoardType;
import com.guillaumevdn.gcore.lib.data.board.singleton.ConnectorSingletonJson;
import com.guillaumevdn.gcore.lib.data.board.singleton.SingletonBoard;
import com.guillaumevdn.gcore.lib.entity.EntityUtils;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class BoardLocalQC extends SingletonBoard {

	private static BoardLocalQC instance = null;

	public static BoardLocalQC inst() {
		return instance;
	}

	public BoardLocalQC() {
		super(QuestCreator.inst(), "questcreator_local", BoardType.LOCAL, 20 * 60);
		instance = this;
	}

	@Override
	protected void onPulledAll() {
		ConfigQC.serverVariables.forEach((variable, def) -> {
			if (!serverVariables.containsKey(variable)) {
				setServerVariable(variable, def);
			}
		});
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- board
	// ----------------------------------------------------------------------------------------------------

	// ----- not shared (main thread only)
	private Map<UUID, List<ItemStack>> respawnGive = new HashMap<>();
	private Map<UUID, UUID> linkedQuestEntities = new HashMap<>(); // entities can't retain custom NBT tags, so we store their UUIDs
	private Set<UUID> spawnerSpawnedEntities = new HashSet<>();

	// ----- shared
	private RWLowerCaseHashMap<String> serverVariables = new RWLowerCaseHashMap<>(5, 1f);

	// -----

	public Map<UUID, List<ItemStack>> getRespawnGive() {
		return Collections.unmodifiableMap(respawnGive);
	}

	public List<ItemStack> getRespawnGive(UUID player) {
		return Collections.unmodifiableList(respawnGive.getOrDefault(player, new ArrayList<>()));
	}

	public Map<UUID, UUID> getLinkedQuestEntities() {
		return Collections.unmodifiableMap(linkedQuestEntities);
	}

	public Set<UUID> getSpawnerSpawnedEntities() {
		return Collections.unmodifiableSet(spawnerSpawnedEntities);
	}

	public boolean wasSpawnedBySpawner(Entity entity) {
		return spawnerSpawnedEntities.contains(entity.getUniqueId());
	}

	// -----

	public void clearRespawnGive(UUID player) {
		if (respawnGive.containsKey(player)) {
			respawnGive.remove(player);
			setToSave();
		}
	}

	public void addRespawnGive(UUID player, ItemStack item) {
		respawnGive.computeIfAbsent(player, __ -> new ArrayList<>()).add(item);
		setToSave();
	}

	public void setLinkedQuestEntity(UUID mob, UUID quest) {
		if (!mob.equals(linkedQuestEntities.put(mob, quest))) {
			setToSave();
		}
	}

	public void setSpawnerSpawnedEntity(UUID mob) {
		if (spawnerSpawnedEntities.add(mob)) {
			setToSave();
		}
	}

	public void cleanEntities() {
		int size = linkedQuestEntities.size() + spawnerSpawnedEntities.size();
		CollectionUtils.iterate(linkedQuestEntities.entrySet(), (next, it) -> {
			if (EntityUtils.getEntityByUUID(next.getKey()) == null) {
				it.remove();
			}
		});
		CollectionUtils.iterate(spawnerSpawnedEntities, (next, it) -> {
			if (EntityUtils.getEntityByUUID(next) == null) {
				it.remove();
			}
		});
		if (size != linkedQuestEntities.size() + spawnerSpawnedEntities.size()) {
			setToSave();
		}
	}

	public void removeLinkedQuestEntity(UUID mob) {
		if (linkedQuestEntities.remove(mob) != null) {
			setToSave();
		}
	}

	public void removeSpawnerSpawnedEntity(UUID mob) {
		if (spawnerSpawnedEntities.remove(mob)) {
			setToSave();
		}
	}

	// ----- variables

	public Set<String> getServerVariables() {
		return Collections.unmodifiableSet(serverVariables.copyKeys());
	}

	public boolean hasServerVariable(String variable) {
		return serverVariables.containsKey(variable);
	}

	public String getServerVariable(String variable) {
		String value = serverVariables.get(variable);
		return value != null ? value : ConfigQC.defaultVariables.getOrDefault(variable, "0");
	}

	public double getServerVariableAsDouble(String variable) {
		Double value = NumberUtils.doubleOrNull(getServerVariable(variable));
		return value != null ? value : 0d;
	}

	public void setServerVariable(String variable, String value) {
		if (value == null) {
			deleteServerVariable(variable);
		} else if (serverVariables.replaceIfNot(variable, value)) {
			setToSave();
		}
	}

	public void deleteServerVariable(String variable) {
		if (serverVariables.remove(variable) != null) {
			setToSave();
		}
	}

	// ----- player placed blocks (api redirection)

	@Deprecated
	public boolean wasPlacedByPlayer(BlockState block) {
		return BoardLocalPlayerBlocksQC.inst().wasPlacedByPlayer(block);
	}

	@Deprecated
	public boolean wasPlacedByPlayer(Block block) {
		return BoardLocalPlayerBlocksQC.inst().wasPlacedByPlayer(block);
	}

	@Deprecated
	public void setPlacedByPlayer(Block block) {
		BoardLocalPlayerBlocksQC.inst().setPlacedByPlayer(block);
	}

	@Deprecated
	public void setPlacedByPlayer(String world, int x, int y, int z, Mat type) {
		BoardLocalPlayerBlocksQC.inst().setPlacedByPlayer(world, x, y, z, type);
	}

	@Deprecated
	public void removePlacedByPlayer(Block block) {
		BoardLocalPlayerBlocksQC.inst().removePlacedByPlayer(block);
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- data
	// ----------------------------------------------------------------------------------------------------

	public static class Wrapper {

		private Map<UUID, List<ItemStack>> respawnGive;
		private Set<UUID> spawnerSpawnedEntities;
		private Map<UUID, UUID> linkedQuestEntitiesMap; // just 'spawnerSpawnedEntities' was the set version, which we will not convert
		private Map<String, String> serverVariables;

	}

	@Override
	protected ConnectorSingletonJson<Wrapper> createConnectorJson() {
		return new ConnectorSingletonJson<Wrapper>(this, Wrapper.class) {

			@Override
			public File getFile() {
				return QuestCreator.inst().getDataFile("data_v6/local.json");
			}

			@Override
			protected void wrapJsonData(Wrapper wrapper) {
				wrapper.respawnGive = BoardLocalQC.this.respawnGive;
				wrapper.linkedQuestEntitiesMap = BoardLocalQC.this.linkedQuestEntities;
				wrapper.serverVariables = BoardLocalQC.this.serverVariables.copy(); // avoid UnsupportedOperationException
			}

			@Override
			protected void unwrapJsonData(Wrapper wrapper) {
				if (wrapper.respawnGive != null)
					BoardLocalQC.this.respawnGive.putAll(wrapper.respawnGive);
				if (wrapper.linkedQuestEntitiesMap != null)
					BoardLocalQC.this.linkedQuestEntities.putAll(wrapper.linkedQuestEntitiesMap);
				if (wrapper.spawnerSpawnedEntities != null)
					BoardLocalQC.this.spawnerSpawnedEntities.addAll(wrapper.spawnerSpawnedEntities);
				if (wrapper.serverVariables != null)
					BoardLocalQC.this.serverVariables.putAll(wrapper.serverVariables);
			}

		};
	}

	@Override
	protected BoardConnector createConnectorMySQL() {
		throw new UnsupportedOperationException();
	}

	@Override
	protected BoardConnector createConnectorSQLite() {
		throw new UnsupportedOperationException();
	}

}
