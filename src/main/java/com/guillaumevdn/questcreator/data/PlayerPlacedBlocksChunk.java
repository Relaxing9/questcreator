package com.guillaumevdn.questcreator.data;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.gcore.lib.tuple.Triple;
import com.guillaumevdn.gcore.lib.wrapper.WrapperBoolean;
import com.guillaumevdn.questcreator.ConfigQC;

/**
 * @author GuillaumeVDN
 */
public class PlayerPlacedBlocksChunk {

	private final RWHashMap<Integer, /* by x */ RWHashMap<Integer, /* by z */ RWHashMap<Integer, PlayerPlacedBlock> /*
																													 * blocks on the y coordinate that were
																													 * placed by players
																													 */ >> blocks = new RWHashMap<>(5, 1f);
	final RWHashSet<Triple<Integer, Integer, Integer>> mustRemoveFromDB = new RWHashSet<>(10);

	boolean wasPlacedByPlayer(int x, int y, int z, Mat currentType) {
		RWHashMap<Integer, PlayerPlacedBlock> byY = blocks.computeIfAbsent(x, __ -> new RWHashMap<>(10, 1f)).computeIfAbsent(z, __ -> new RWHashMap<>(10, 1f));
		return byY.compute(y, (__, mapped) -> {
			if (mapped != null && System.currentTimeMillis() > mapped.placed + ConfigQC.playerPlacedBlocksCacheRemovalMillis) { // remove if outdated
				return null;
			}
			if (mapped != null && mapped.mat.isAir()) { // update if is AIR (converted from old valuesCache)
				return new PlayerPlacedBlock(currentType, System.currentTimeMillis());
			}
			if (mapped == null || mapped.mat.equals(currentType)) { // same type
				return mapped;
			}
			String currentName = currentType.getData().getDataName();
			String mappedName = mapped.mat.getData().getDataName();
			if (currentName.equals("KELP_PLANT") && mappedName.equals("KELP")) {
				return mapped; // when you place kelp on the top of a kelp, it becomes a kelp plant itself
			}
			if (currentName.contains("STRIPPED_") || currentName.contains("CARVED_")) {
				if (mappedName.equals(currentName.replace("STRIPPED_", "").replace("CARVED_", ""))) {
					return mapped; // tolerate stripped logs and carved pumpkins ; since checking for the STRIP object can be done asynchronously, we
									// consider those as the same block temporarily to check if they were placed by players
				}
			}
			if (currentName.equals("DIRT_PATH") && !mappedName.equals("DIRT_PATH")) {
				return mapped; // tolerate dirt path ; since checking for the MAKE PATH object can be done asynchronously, we consider those as the
								// same block temporarily to check if they were placed by players
			}
			return null; // remove if not the same type
		}) != null;
	}

	public PlayerPlacedBlock setPlacedByPlayer(int x, int y, int z, Mat type, boolean updateInDb) {
		return setPlacedByPlayer(x, y, z, type, System.currentTimeMillis(), updateInDb);
	}

	public PlayerPlacedBlock setPlacedByPlayer(int x, int y, int z, Mat type, long placed, boolean updateInDb) {
		PlayerPlacedBlock pl = new PlayerPlacedBlock(type, placed);

		if (updateInDb) {
			pl.setMustUpdateInDB(true);
		}

		blocks.computeIfAbsent(x, __ -> new RWHashMap<>(10, 1f)).computeIfAbsent(z, __ -> new RWHashMap<>(10, 1f)).put(y, pl);
		mustRemoveFromDB.remove(Triple.of(x, y, z));

		return pl;
	}

	/** @return true if any changes were made */
	boolean removePlacedByPlayer(int x, int y, int z) {
		RWHashMap<Integer, RWHashMap<Integer, PlayerPlacedBlock>> byZ = blocks.get(x);
		if (byZ != null) {
			RWHashMap<Integer, PlayerPlacedBlock> byY = byZ.get(z);
			if (byY != null) {
				PlayerPlacedBlock removed = byY.remove(y);
				if (removed != null) {
					mustRemoveFromDB.add(Triple.of(x, y, z));
					if (byY.isEmpty()) {
						byZ.remove(z);
						if (byZ.isEmpty()) {
							blocks.remove(x);
						}
					}
				}
				return true;
			}
		}
		return false;
	}

	void processToUpdateInDB(QuadriConsumer<Integer, Integer, Integer, PlayerPlacedBlock> consumer) {
		blocks.forEach((x, byZ) -> {
			byZ.forEach((z, byY) -> {
				byY.forEach((y, block) -> {
					if (block.mustUpdateInDB()) {
						consumer.accept(x, y, z, block);
						block.setMustUpdateInDB(false);
					}
				});
			});
		});
	}

	void markAllToUpdateInDB() {
		blocks.forEach((x, byZ) -> {
			byZ.forEach((z, byY) -> {
				byY.forEach((y, block) -> {
					block.setMustUpdateInDB(true);
				});
			});
		});
	}

	boolean markExpiredToRemoveInDB() {
		final long removeBelowPlaced = System.currentTimeMillis() - ConfigQC.playerPlacedBlocksCacheRemovalMillis;
		WrapperBoolean changed = WrapperBoolean.of(false);
		blocks.iterateAndModify((x, byZ, iterBlocks) -> {
			byZ.iterateAndModify((z, byY, iterByZ) -> {
				byY.iterateAndModify((y, block, iterByY) -> {
					if (block.placed < removeBelowPlaced) {
						iterByY.remove();
						mustRemoveFromDB.add(Triple.of(x, y, z));
						changed.set(true);
					}
				});
				if (byY.isEmpty())
					iterByZ.remove();
			});
			if (byZ.isEmpty())
				iterBlocks.remove();
		});
		return changed.get();
	}

	public void writeJson(DataIO writer) {
		writer.writeObject("blocks", wX -> {
			blocks.forEach((x, byZ) -> {
				wX.writeObject("" + x, wZ -> {
					byZ.forEach((z, byY) -> {
						wZ.writeObject("" + z, wY -> {
							byY.forEach((y, block) -> {
								wY.write("" + y, block.mat.getId() + "-" + block.placed);
								block.setMustUpdateInDB(false);
							});
						});
					});
				});
			});
		});
	}

	public void readJson(DataIO reader) {
		// here we read 3 simple maps because it's a map of map of map of values
		// objects have to be simpler
		reader.readSimpleMap("blocks", Integer.class, blocks, (keyX, __, xMapReader) -> {
			return xMapReader.readSimpleMap(keyX, Integer.class, new RWHashMap<>(10, 1f), (keyZ, ___, zMapReader) -> {
				return zMapReader.readSimpleMap(keyZ, Integer.class, new RWHashMap<>(10, 1f), (keyY, ____, yMapReader) -> {
					String[] split = yMapReader.readString(keyY).split("\\-");
					Mat mat = Serializer.MAT.deserialize(split[0]);
					return mat == null ? null : new PlayerPlacedBlock(mat, Long.parseLong(split[1]));
				});
			});
		});
	}

}
