package com.guillaumevdn.questcreator.migration.v6_32;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.ChunkPos;
import com.guillaumevdn.questcreator.data.PlayerPlacedBlocksChunk;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_32 extends MigrationNextMinor {

	public MigrationV6_32() {
		super(QuestCreator.inst(), "data_v6", 6, 32);
	}

	@Override
	protected void doMigrate() throws Throwable {
		attemptOperation("migrate player placed blocks cache to the new system", BackupBehavior.RESTORE, () -> {
			File file = getPluginFile("data_v6/local.json");
			if (file.exists()) {
				long now = System.currentTimeMillis();
				Wrapper wrapper;
				try (FileReader reader = new FileReader(file)) {
					wrapper = getPlugin().getGson().fromJson(reader, Wrapper.class);
				}
				if (wrapper.playerPlacedBlocks != null || wrapper.playerPlacedBlocksMap != null) {
					Map<ChunkPos, PlayerPlacedBlocksChunk> chunks = new HashMap<>();
					if (wrapper.playerPlacedBlocks != null) {
						for (Entry<String, Map<Integer, Map<Integer, Set<Integer>>>> byWorld : wrapper.playerPlacedBlocks.entrySet()) {
							log("> ... reading blocks for world " + byWorld.getKey());
							for (Entry<Integer, Map<Integer, Set<Integer>>> byX : byWorld.getValue().entrySet()) {
								for (Entry<Integer, Set<Integer>> byZ : byX.getValue().entrySet()) {
									for (int y : byZ.getValue()) {
										readPlacedByPlayer(chunks, byWorld.getKey(), byX.getKey(), y, byZ.getKey(), CommonMats.AIR, now);
									}
								}
							}
						}
					}
					if (wrapper.playerPlacedBlocksMap != null) {
						for (Entry<String, Map<Integer, Map<Integer, Map<Integer, String>>>> byWorld : wrapper.playerPlacedBlocksMap.entrySet()) {
							log("> ... reading blocks for world " + byWorld.getKey());
							for (Entry<Integer, Map<Integer, Map<Integer, String>>> byX : byWorld.getValue().entrySet()) {
								for (Entry<Integer, Map<Integer, String>> byZ : byX.getValue().entrySet()) {
									for (Entry<Integer, String> y : byZ.getValue().entrySet()) {
										String[] split = y.getValue().split("-");
										Mat mat = Serializer.MAT.deserialize(split[0]);
										if (mat != null) {
											readPlacedByPlayer(chunks, byWorld.getKey(), byX.getKey(), y.getKey(), byZ.getKey(), mat, Long.parseLong(split[1]));
										}
									}
								}
							}
						}
					}
					if (!chunks.isEmpty()) {
						log("> ... writing " + chunks.size() + " chunk" + (chunks.size() > 1 ? "s" : ""));
						for (Entry<ChunkPos, PlayerPlacedBlocksChunk> chunk : chunks.entrySet()) {
							File chunkFile = getPlugin().getDataFile("data_v6/local_player_blocks/" + chunk.getKey() + ".json");
							FileUtils.reset(chunkFile);
							try (FileWriter writer = new FileWriter(chunkFile)) {
								getPlugin().getGson().toJson(chunk.getValue(), PlayerPlacedBlocksChunk.class, writer);
							}
							countMod();
						}
					}

					log("> ... writing local board");
					wrapper.playerPlacedBlocks = null;
					wrapper.playerPlacedBlocksMap = null;
					FileUtils.reset(file);
					try (FileWriter writer = new FileWriter(file)) {
						getPlugin().getPrettyGson().toJson(wrapper, Wrapper.class, writer);
					}
					countMod();
				}
			}
		});
	}

	private static void readPlacedByPlayer(Map<ChunkPos, PlayerPlacedBlocksChunk> chunks, String world, int x, int y, int z, Mat type, long when) {
		if (type != null) {
			chunks.computeIfAbsent(ChunkPos.ofBlock(world, x, z), __ -> new PlayerPlacedBlocksChunk()).setPlacedByPlayer(x, y, z, type, when, false);
		}
	}

	@SuppressWarnings("unused")
	private static class Wrapper {

		private Map<UUID, List<ItemStack>> respawnGive;
		private Set<UUID> spawnerSpawnedEntities;
		private Map<UUID, UUID> linkedQuestEntitiesMap; // just 'spawnerSpawnedEntities' was the set version, which we will not convert
		private Map<String, String> serverVariables;

		private Map<String, Map<Integer, Map<Integer, Set<Integer>>>> playerPlacedBlocks = null; // old version, convert
		private Map<String, Map<Integer, Map<Integer, Map<Integer, String>>>> playerPlacedBlocksMap = null; // just 'playerPlacedBlocks' was the set version ;
																											// old version, convert as well

	}

}
