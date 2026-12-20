package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import javax.annotation.Nullable;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyed;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyedJson;
import com.guillaumevdn.gcore.lib.data.board.keyed.KeyedBoardLocal;
import com.guillaumevdn.gcore.lib.data.sql.MySQLHandler;
import com.guillaumevdn.gcore.lib.data.sql.Query;
import com.guillaumevdn.gcore.lib.data.sql.SQLHandler;
import com.guillaumevdn.gcore.lib.data.sql.SQLiteHandler;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.tuple.Triple;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class BoardLocalPlayerBlocksQC extends KeyedBoardLocal<ChunkPos, PlayerPlacedBlocksChunk> {

	private static BoardLocalPlayerBlocksQC instance = null;

	public static BoardLocalPlayerBlocksQC inst() {
		return instance;
	}

	public BoardLocalPlayerBlocksQC() {
		super(QuestCreator.inst(), "questcreator_local_player_blocks", PlayerPlacedBlocksChunk.class, 20 * 60);
		instance = this;
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- board
	// ----------------------------------------------------------------------------------------------------

	public boolean wasPlacedByPlayer(BlockState block) {
		return wasPlacedByPlayer(block.getWorld(), block.getX(), block.getY(), block.getZ(), Mat.fromBlock(block).orAir());
	}

	public boolean wasPlacedByPlayer(Block block) {
		return wasPlacedByPlayer(block.getWorld(), block.getX(), block.getY(), block.getZ(), Mat.fromBlock(block).orAir());
	}

	private boolean wasPlacedByPlayer(World world, int x, int y, int z, Mat current) {
		if (ConfigQC.playerPlacedBlocksCacheRemovalMillis <= 0L) {
			return false;
		}

		final ChunkPos key = ChunkPos.ofBlock(world, x, z);
		final PlayerPlacedBlocksChunk blocks = computeValueIfAbsent(key, __ -> new PlayerPlacedBlocksChunk());

		return blocks.wasPlacedByPlayer(x, y, z, current);

		/*
		 * WrapperBoolean res = WrapperBoolean.of(false); // kinda cringe
		 * 
		 * fetchValue(BukkitThread.current(), key, found -> { res.set(found.wasPlacedByPlayer(x, y, z, current)); }, () -> new
		 * PlayerPlacedBlocksChunk(), false, true);
		 * 
		 * return res.get();
		 */
	}

	public void setPlacedByPlayer(Block block) {
		setPlacedByPlayer(block.getWorld(), block.getX(), block.getY(), block.getZ(), Mat.fromBlock(block).orElse(null));
	}

	public void setPlacedByPlayer(World world, int x, int y, int z, Mat type) {
		setPlacedByPlayer(world.getName(), x, y, z, type);
	}

	public void setPlacedByPlayer(String world, int x, int y, int z, Mat type) {
		if (type == null) {
			return;
		}
		if (ConfigQC.playerPlacedBlocksCacheRemovalMillis <= 0L) {
			return;
		}
		if (!ConfigQC.playerBlocksCacheFilter.isEmpty() && !ConfigQC.playerBlocksCacheFilter.contains(type)) {
			return;
		}
		QuestCreator.inst().operateAsync(() -> { // don't block main thread
			final ChunkPos key = ChunkPos.ofBlock(world, x, z);
			final PlayerPlacedBlocksChunk blocks = computeValueIfAbsent(key, __ -> new PlayerPlacedBlocksChunk());

			blocks.setPlacedByPlayer(x, y, z, type, true);
			addCachedToSave(key);

			/*
			 * fetchValue(BukkitThread.SYNC, key, found -> { found.setPlacedByPlayer(x, y, z, type, true); addCachedToSave(key); },
			 * () -> new PlayerPlacedBlocksChunk(), false, true);
			 */
		});
	}

	public void removePlacedByPlayer(Block block) {
		if (ConfigQC.playerPlacedBlocksCacheRemovalMillis <= 0L) {
			return;
		}

		QuestCreator.inst().operateAsync(() -> { // don't block main thread
			final ChunkPos key = ChunkPos.ofBlock(block);
			final PlayerPlacedBlocksChunk blocks = getCachedValue(key);

			if (blocks != null && blocks.removePlacedByPlayer(block.getX(), block.getY(), block.getZ())) {
				addCachedToSave(key);
			}

			/*
			 * fetchValue(BukkitThread.SYNC, key, found -> { if (found.removePlacedByPlayer(block.getX(), block.getY(),
			 * block.getZ())) { addCachedToSave(key); } }, () -> new PlayerPlacedBlocksChunk(), false, true);
			 */
		});
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- data
	// ----------------------------------------------------------------------------------------------------

	@Override
	protected void beforeDisposeCacheElement(BukkitThread thread, ChunkPos key, PlayerPlacedBlocksChunk value) {
		PlayerPlacedBlocksChunk chunk = getCachedValue(key);
		if (chunk != null) {
			// remove expired blocks
			if (chunk.markExpiredToRemoveInDB()) {
				addCachedToSave(key);
			}
		}
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- json
	// ----------------------------------------------------------------------------------------------------

	@Override
	protected ConnectorKeyed<ChunkPos, PlayerPlacedBlocksChunk> createConnectorJson() {
		return new ConnectorKeyedJson<ChunkPos, PlayerPlacedBlocksChunk>(this) {

			@Override
			public File getRoot() {
				return QuestCreator.inst().getDataFile("data_v6/local_player_blocks/");
			}

			@Override
			public File getFile(ChunkPos key) {
				return QuestCreator.inst().getDataFile("data_v6/local_player_blocks/" + key + ".json");
			}

			@Override
			public ChunkPos getKey(File file) {
				return ChunkPos.fromString(FileUtils.getSimpleName(file));
			}

			@Override
			protected void onPushedElement(ChunkPos key, @Nullable PlayerPlacedBlocksChunk value) {
				if (value != null) {
					value.mustRemoveFromDB.clear();
				}
			}

			@Override
			public void forcePushAllCached() throws Throwable {
				board.iterateCache((key, value) -> {
					value.markAllToUpdateInDB();
				});
				super.forcePushAllCached();
			}

		};
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- mysql
	// ----------------------------------------------------------------------------------------------------

	private ConnectorKeyed<ChunkPos, PlayerPlacedBlocksChunk> createConnectorSQL(SQLHandler handler) {
		return new ConnectorKeyed<ChunkPos, PlayerPlacedBlocksChunk>(this) {

			public String tableName() {
				return board.getId();
			}

			@Override
			public void shutdown() {
				handler.shutdown();
			}

			@Override
			public void remoteInit() throws Throwable {
				if (handler instanceof SQLiteHandler) {
					handler.performUpdateQuery(board.getPlugin(), board.getLogger(),
							"CREATE TABLE IF NOT EXISTS " + tableName() + " (" + "world VARCHAR(75) NOT NULL," + "chunkX INTEGER NOT NULL,"
									+ "chunkZ INTEGER NOT NULL," + "x INTEGER NOT NULL," + "y INTEGER NOT NULL," + "z INTEGER NOT NULL,"
									+ "mat VARCHAR(50) NOT NULL," + "placed BIGINT NOT NULL," + "PRIMARY KEY(world, x, y, z)" + ");");
				} else {
					handler.performUpdateQuery(board.getPlugin(), board.getLogger(),
							"CREATE TABLE IF NOT EXISTS " + tableName() + " (" + "world VARCHAR(75) NOT NULL," + "chunkX INTEGER NOT NULL,"
									+ "chunkZ INTEGER NOT NULL," + "x INTEGER NOT NULL," + "y INTEGER NOT NULL," + "z INTEGER NOT NULL,"
									+ "mat VARCHAR(50) NOT NULL," + "placed BIGINT NOT NULL," + "PRIMARY KEY(world, x, y, z)"
									+ ") ENGINE=InnoDB DEFAULT CHARSET = 'utf8';");
				}

				// remove expired blocks
				long removePlacedBefore = System.currentTimeMillis() - ConfigQC.playerPlacedBlocksCacheRemovalMillis;
				handler.performUpdateQuery(board.getPlugin(), board.getLogger(), "DELETE FROM " + tableName() + " WHERE placed < " + removePlacedBefore + ";");
			}

			@Override
			public void remotePullAll() throws Throwable {
				remotePull(Query.buildSelectAll(tableName()), () -> board.clearCache());
			}

			@Override
			public void remotePullElements(Set<ChunkPos> references) throws Throwable {
				if (references.isEmpty())
					return;
				String query = "SELECT * FROM " + tableName() + " ";
				int i = -1;
				for (ChunkPos ref : references) {
					query += (++i == 0 ? "WHERE" : "OR") + " (world = " + Query.escapeValue(ref.getWorld()) + " AND chunkX = " + ref.getX() + " AND chunkZ = "
							+ ref.getZ() + ")";
				}
				query += ";";
				remotePull(new Query(query), () -> board.removeElementsFromCache(references));
			}

			private void remotePull(Query query, Runnable beforeSetProcessing) throws Throwable {
				handler.performGetQuery(board.getPlugin(), board.getLogger(), query, set -> {
					if (beforeSetProcessing != null) {
						beforeSetProcessing.run();
					}
					while (set.next()) {
						try {
							String world = set.getString("world");
							int x = set.getInt("x");
							int y = set.getInt("y");
							int z = set.getInt("z");
							Mat mat = Mat.firstFromIdOrDataName(set.getString("mat")).orElse(null);
							long placed = set.getLong("placed");

							if (mat != null) {
								ChunkPos key = ChunkPos.ofBlock(world, x, z);
								board.computeCacheIfAbsent(key, __ -> new PlayerPlacedBlocksChunk()).setPlacedByPlayer(x, y, z, mat, placed, false);
							}
						} catch (Throwable exception) {
							exception.printStackTrace();
						}
					}
				});
			}

			@Override
			public void forcePushAllCached() throws Throwable {
				board.iterateCache((key, value) -> {
					value.markAllToUpdateInDB();
				});
				super.forcePushAllCached();
			}

			@Override
			public void remotePushElements(Set<ChunkPos> refs) throws Throwable {
				if (refs.isEmpty())
					return;
				for (Collection<? extends ChunkPos> references : CollectionUtils.splitCollection(refs, 999)) { // multiple VALUES are limited to 1000 elements ;
																												// https://stackoverflow.com/questions/452859/inserting-multiple-rows-in-a-single-sql-query#comment22032805_452934

					// delete query
					Query query = new Query();
					// Use standard OR predicates instead of WHERE (world,x,y,z) IN (VALUES ...) so older SQLite (< 3.15, e.g. MC 1.7.10) works cleanly
					String deleteQuery = "DELETE FROM " + tableName() + " WHERE ";
					boolean delOne = false;
					for (ChunkPos key : references) {
						PlayerPlacedBlocksChunk value = getCachedValue(key);
						if (value != null) {
							HashSet<Triple<Integer, Integer, Integer>> toRemove = value.mustRemoveFromDB.consume();
							for (Triple<Integer, Integer, Integer> block : toRemove) {
								if (delOne) {
									deleteQuery += " OR ";
								} else {
									delOne = true;
								}
								deleteQuery += "(world=" + Query.escapeValue(key.getWorld()) + " AND x=" + block.getA() + " AND y=" + block.getB() + " AND z=" + block.getC() + ")";
							}
						}
					}
					if (delOne) {
						deleteQuery += ";";
						query.add(deleteQuery);

						if (handler instanceof SQLiteHandler) { // one query at once in SQLite, no semicolons
							handler.performUpdateQuery(board.getPlugin(), board.getLogger(), query);
							query = new Query();
						}
					}

					// insert query
					boolean sqlite = handler instanceof SQLiteHandler;
					Query insertQuery = new Query();
					// Use INSERT OR REPLACE for SQLite so older SQLite versions (< 3.24, e.g. MC 1.7 - 1.12) that lack ON CONFLICT syntax work cleanly
					insertQuery.add((sqlite ? "INSERT OR REPLACE INTO " : "INSERT INTO ") + tableName() + " (world,x,y,z,chunkX,chunkZ,mat,placed) VALUES ");

					WrapperInteger i = WrapperInteger.of(-1);
					for (ChunkPos key : references) {
						PlayerPlacedBlocksChunk value = getCachedValue(key);
						if (value != null) {
							value.processToUpdateInDB((x, y, z, block) -> {
								String q = i.alter(1) != 0 ? "," : "";
								q += "(" + Query.escapeValue(key.getWorld()) + "," + x + "," + y + "," + z + "," + (x >> 4) + "," + (z >> 4) + ","
										+ Query.escapeValue(block.mat.getId()) + "," + block.placed + ")";
								insertQuery.add(q);
							});
						}
					}

					if (i.get() != -1) {
						if (sqlite) {
							insertQuery.add(";");
						} else if (ConfigGCore.mySQLPre8019) {
							insertQuery.add(" ON DUPLICATE KEY UPDATE " + "mat = VALUES(mat), " + "placed = VALUES(placed)" + ";");
						} else {
							insertQuery.add(" AS new ON DUPLICATE KEY UPDATE " + "mat = new.mat, " + "placed = new.placed" + ";");
						}
						query.add(insertQuery);
					}

					handler.performUpdateQuery(board.getPlugin(), board.getLogger(), query);
				}
			}

			@Override
			public void remoteDeleteElements(Set<ChunkPos> references) throws Throwable {
				if (references.isEmpty())
					return; // let's avoid deleting the whole table just because there's no WHERE clause
				// Use standard OR predicates instead of WHERE (world,x,z) IN (VALUES ...) so older SQLite (< 3.15, e.g. MC 1.7.10) works cleanly
				String deleteQuery = "DELETE FROM " + tableName() + " WHERE ";
				int i = -1;
				for (ChunkPos key : references) {
					String q = ++i != 0 ? " OR " : "";
					q += "(world=" + Query.escapeValue(key.getWorld()) + " AND x=" + key.getX() + " AND z=" + key.getZ() + ")";
					deleteQuery += q;
				}
				deleteQuery += ";";
				handler.performUpdateQuery(board.getPlugin(), board.getLogger(), new Query(deleteQuery));
			}

		};
	}

	@Override
	protected ConnectorKeyed<ChunkPos, PlayerPlacedBlocksChunk> createConnectorMySQL() {
		return createConnectorSQL(new MySQLHandler(ConfigGCore.createMySQLConnector(getPlugin())));
	}

	@Override
	protected ConnectorKeyed<ChunkPos, PlayerPlacedBlocksChunk> createConnectorSQLite() {
		return createConnectorSQL(new SQLiteHandler(getPlugin(), QuestCreator.inst().getDataFile("data_v6/local_player_blocks.sqlite.db")));
	}

}
