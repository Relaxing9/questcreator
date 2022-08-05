package com.guillaumevdn.questcreator.data.furnaces;

import java.io.File;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import org.bukkit.block.Block;
import org.bukkit.block.Furnace;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyed;
import com.guillaumevdn.gcore.lib.data.board.keyed.ConnectorKeyedJson;
import com.guillaumevdn.gcore.lib.data.board.keyed.KeyedBoardLocal;
import com.guillaumevdn.gcore.lib.data.sql.Query;
import com.guillaumevdn.gcore.lib.data.sql.SQLHandler;
import com.guillaumevdn.gcore.lib.data.sql.SQLiteHandler;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.gui.InventoryState;
import com.guillaumevdn.gcore.lib.location.Point;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class BoardLocalPlayerFurnacesQC extends KeyedBoardLocal<Point, FurnaceData> {

	private static BoardLocalPlayerFurnacesQC instance = null;
	public static BoardLocalPlayerFurnacesQC inst() { return instance; }

	public BoardLocalPlayerFurnacesQC() {
		super(QuestCreator.inst(), "questcreator_local_player_furnaces", FurnaceData.class, 20 * 60);
		instance = this;
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- json
	// ----------------------------------------------------------------------------------------------------

	@Override
	protected ConnectorKeyed<Point, FurnaceData> createConnectorJson() {
		return new ConnectorKeyedJson<Point, FurnaceData>(this) {
			@Override
			public File getRoot() {
				return QuestCreator.inst().getDataFile("data_v6/local_player_furnaces/");
			}

			@Override
			public File getFile(Point key) {
				return QuestCreator.inst().getDataFile("data_v6/local_player_furnaces/" + key + ".json");
			}

			@Override
			public Point getKey(File file) {
				return Point.fromString(FileUtils.getSimpleName(file));
			}
		};
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- mysql
	// ----------------------------------------------------------------------------------------------------

	private ConnectorKeyed<Point, FurnaceData> createConnectorSQL(SQLHandler handler) {
		return new ConnectorKeyed<Point, FurnaceData>(this) {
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
							"CREATE TABLE IF NOT EXISTS " + tableName() + " ("
									+ "world VARCHAR(75) NOT NULL,"
									+ "x INTEGER NOT NULL,"
									+ "y INTEGER NOT NULL,"
									+ "z INTEGER NOT NULL,"
									+ "player CHAR(36) NOT NULL,"
									+ "currentState BIGINT NOT NULL,"
									+ "PRIMARY KEY(world, x, y, z)"
									+ ");"
							);
				} else {
					handler.performUpdateQuery(board.getPlugin(), board.getLogger(),
							"CREATE TABLE IF NOT EXISTS " + tableName() + " ("
									+ "world VARCHAR(75) NOT NULL,"
									+ "x INTEGER NOT NULL,"
									+ "y INTEGER NOT NULL,"
									+ "z INTEGER NOT NULL,"
									+ "player CHAR(36) NOT NULL,"
									+ "currentState BIGINT NOT NULL,"
									+ "PRIMARY KEY(world, x, y, z)"
									+ ") ENGINE=InnoDB DEFAULT CHARSET = 'utf8';"
							);
				}
			}

			@Override
			public void remotePullAll() throws Throwable {
				remotePull(Query.buildSelectAll(tableName()), () -> board.clearCache());
			}

			@Override
			public void remotePullElements(Set<Point> references) throws Throwable {
				if (references.isEmpty()) return;
				String query = "SELECT * FROM " + tableName() + " ";
				int i = -1;
				for (Point ref : references) {
					query += (++i == 0 ? "WHERE" : "OR") + " (world = " + Query.escapeValue(ref.getWorldName()) + " AND x = " + ref.getX() + " AND y = " + ref.getY() + " AND z = " + ref.getZ() + ")";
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
							UUID player = UUID.fromString(set.getString("player"));
							InventoryState currentState = QuestCreator.inst().getGson().fromJson(set.getString("currentState"), InventoryState.class);

							if (currentState != null) {
								Point key = new Point(world, x, y, z);
								board.putInCache(key, new FurnaceData(player, currentState));

								getPlugin().operateSync(() -> {
									Block block = key.toBlock();
									Furnace furnace = block == null ? null : ObjectUtils.castOrNull(block.getState(), Furnace.class);
									if (furnace != null) {
										currentState.setInventory(furnace.getInventory());
									}
								});
							}
						} catch (Throwable exception) {
							exception.printStackTrace();
						}
					}
				});
			}

			@Override
			public void remotePushElements(Set<Point> refs) throws Throwable {
				if (refs.isEmpty()) return;
				for (Collection<? extends Point> references : CollectionUtils.splitCollection(refs, 999)) {  // multiple VALUES are limited to 1000 elements ; https://stackoverflow.com/questions/452859/inserting-multiple-rows-in-a-single-sql-query#comment22032805_452934

					// insert query
					Query insertQuery = new Query();
					insertQuery.add("INSERT INTO " + tableName() + " (world,x,y,z,player,currentState) VALUES ");

					int i = -1;
					for (Point key : references) {
						FurnaceData value = getCachedValue(key);
						if (value != null) {
							String q = ++i != 0 ? "," : "";
							q += "(" + Query.escapeValue(key.getWorldName()) + "," + key.getX() + "," + key.getY() + "," + key.getZ() + "," + Query.escapeValue(value.getPlayer().toString()) + "," + Query.escapeValue(QuestCreator.inst().getGson().toJson(value.getCurrentState())) + ")";
							insertQuery.add(q);
						}
					}

					if (handler instanceof SQLiteHandler) {
						insertQuery.add(" ON CONFLICT(world,x,y,z) DO UPDATE SET "
								+ "player = excluded.player, "
								+ "currentState = excluded.currentState"
								+ ";");
					} else if (ConfigGCore.mySQLPre8019) {
						insertQuery.add(" ON DUPLICATE KEY UPDATE "
								+ "player = VALUES(player), "
								+ "currentState = VALUES(currentState), "
								+ ";");
					} else {
						insertQuery.add(" AS new ON DUPLICATE KEY UPDATE "
								+ "player = new.player, "
								+ "currentState = new.currentState"
								+ ";");
					}

					handler.performUpdateQuery(board.getPlugin(), board.getLogger(), insertQuery);
				}
			}

			@Override
			public void remoteDeleteElements(Set<Point> references) throws Throwable {
				if (references.isEmpty()) return;  // let's avoid deleting the whole table just because there's no WHERE clause
				String deleteQuery = "DELETE FROM " + tableName() + " WHERE (world,x,y,z) IN ( VALUES ";
				int i = -1;
				for (Point key : references) {
					String q = ++i != 0 ? "," : "";
					q += "(" + Query.escapeValue(key.getWorldName()) + "," + key.getX() + "," + key.getZ() + ")";
					deleteQuery += q;
				}
				deleteQuery += " );";
				handler.performUpdateQuery(board.getPlugin(), board.getLogger(), new Query(deleteQuery));
			}

		};
	}

	@Override
	protected ConnectorKeyed<Point, FurnaceData> createConnectorMySQL() {
		return createConnectorSQL(GCore.inst().getMySQLHandler());
	}

	@Override
	protected ConnectorKeyed<Point, FurnaceData> createConnectorSQLite() {
		return createConnectorSQL(new SQLiteHandler(QuestCreator.inst().getDataFile("data_v6/local_player_furnaces.sqlite.db")));
	}

}
