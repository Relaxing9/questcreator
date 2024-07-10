package com.guillaumevdn.questcreator.migration.v6_0.data;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTCompound;
import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWHashSet;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseArrayList;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseHashMap;
import com.guillaumevdn.gcore.lib.concurrency.RWLowerCaseLinkedHashMap;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.data.sql.Query;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.libs.com.google.gson.Gson;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;
import com.guillaumevdn.gcore.migration.v8_0.data.InstantMySQL;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.user.QuestHistory;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.QuestPools;
import com.guillaumevdn.questcreator.data.user.QuestPools.PoolData;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.checkpoint.Checkpoint;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestPath;
import com.guillaumevdn.questcreator.lib.quest.QuestPathObject;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Data extends Migration {

	public MigrationV6Data() {
		super(QuestCreator.inst(), null, "v5 -> v6 (data)", "data_v6/migrated_v6.0.0_data.DONTREMOVE");
	}

	@Override
	public boolean mustMigrate() {
		return true; // if not done already
	}

	private static final List<Quest> EMPTY_QUESTS = CollectionUtils.asUnmodifiableList();

	private final Gson gson = getPlugin().createGsonBuilder().create();
	private final Gson prettyGson = getPlugin().createGsonBuilder().setPrettyPrinting().create();
	private InstantMySQL mysql = null;

	@Override
	protected void doMigrate() throws Throwable {
		YMLConfiguration config = getPlugin().loadConfigurationFile("config.yml");
		Map<UUID, List<Quest>> userQuests = new HashMap<>();

		// init QC serializers
		SerializerQC.QUEST_PATH_OBJECT.getGsonAdapter();

		// local board
		attemptOperation("converting local board", BackupBehavior.NONE, () -> {
			File srcDiskBoard = new File(getPluginFolder().getParentFile() + "/GCore_backup_on_v7/data/questcreator_board.json");
			if (srcDiskBoard.exists()) {
				V5DiskBoard v5 = getPlugin().getPrettyGson().fromJson(new FileReader(srcDiskBoard), V5DiskBoard.class);
				V6LocalBoard local = new V6LocalBoard();
				if (v5.respawnGive != null) {
					v5.respawnGive.forEach((player, items) -> {
						List<ItemStack> converted = new ArrayList<>();
						try {
							items.forEach(item -> converted.add(migrateItemStack(item)));
						} catch (Throwable ignored) {
						}
						if (!converted.isEmpty()) {
							local.respawnGive.put(player, converted);
						}
						countMod();
					});
				}
				toJson(local, new File(getPluginFolder() + "/data_v6/local.json"));
			}
		});

		// mysql
		if (config.readString("data_backend.questcreator_quests_v6", "JSON").equalsIgnoreCase("MYSQL")) {
			// connect
			attemptOperation("connecting to SQLConnector", BackupBehavior.NONE, () -> {
				YMLConfiguration gcoreConfig = GCore.inst().loadConfigurationFile("config.yml");
				String host = gcoreConfig.readMandatoryString("mysql.host");
				String name = gcoreConfig.readMandatoryString("mysql.name");
				String usr = gcoreConfig.readMandatoryString("mysql.user");
				String pwd = gcoreConfig.readMandatoryString("mysql.pass");
				String customArgs = gcoreConfig.readString("mysql.args", "");
				String url = "jdbc:mysql://" + host + "/" + name + "?allowMultiQueries=true" + customArgs;
				mysql = new InstantMySQL(url, usr, pwd);
			});

			// create tables
			attemptOperation("creating SQLConnector tables", BackupBehavior.NONE, () -> {
				mysql.performUpdateQuery(getPlugin(),
						new Query("DROP TABLE IF EXISTS questcreator_quests_v6;" + "CREATE TABLE questcreator_quests_v6(" + "quest_uuid CHAR(36) NOT NULL,"
								+ "data LONGTEXT NOT NULL," + "PRIMARY KEY(quest_uuid)" + ") ENGINE=InnoDB DEFAULT CHARSET = 'utf8';"));
				mysql.performUpdateQuery(getPlugin(), new Query("DROP TABLE IF EXISTS questcreator_users_v6;" + "CREATE TABLE questcreator_users_v6("
						+ "user_uuid CHAR(36) NOT NULL," + "data LONGTEXT NOT NULL," + "PRIMARY KEY(user_uuid)" + ") ENGINE=InnoDB DEFAULT CHARSET = 'utf8';"));
			});

			// quests
			attemptOperation("converting SQLConnector quests board", BackupBehavior.NONE, () -> {
				ResultSet set = mysql.performGetQuery(getPlugin(), new Query("SELECT * FROM questcreator_quests_v5"));
				while (set.next()) {
					UUID uuid = null;
					try {
						// read
						uuid = UUID.fromString(set.getString("id"));
						Quest quest = migrateQuestData(set.getString("data"), null);
						// write
						mysql.performUpdateQuery(getPlugin(), new Query("INSERT INTO questcreator_quests_v6 (quest_uuid,data) VALUES ("
								+ Query.escapeValue(uuid.toString()) + ", " + Query.escapeValue(gson.toJson(quest)) + ");"));
						// then if successful, save to user quests
						quest.getPlayers().forEach(pl -> userQuests.computeIfAbsent(pl, __ -> CollectionUtils.asList(quest)));
						countMod();
					} catch (Throwable exception) {
						error("Couldn't convert saved quest " + uuid + ", skipping", exception);
					}
				}
				set.close();
			});

			// users
			attemptOperation("converting SQLConnector users board", BackupBehavior.NONE, () -> {
				ResultSet set = mysql.performGetQuery(getPlugin(), new Query("SELECT * FROM questcreator_users_v2"));
				while (set.next()) {
					UUID uuid = null;
					try {
						// read
						uuid = migrateUserInfo(set.getString("id"));
						UserQC user = migrateUserData(uuid, set.getString("data"), null, userQuests);
						// write
						mysql.performUpdateQuery(getPlugin(), new Query("INSERT INTO questcreator_users_v6 (user_uuid,data) VALUES ("
								+ Query.escapeValue(uuid.toString()) + ", " + Query.escapeValue(gson.toJson(user)) + ");"));
						countMod();
					} catch (Throwable exception) {
						error("Couldn't convert saved user " + uuid + ", skipping", exception);
					}
				}
				set.close();
			});

			// close connection
			mysql.close();
		}
		// json
		else {

			// quests
			attemptOperation("converting JSON quests board", BackupBehavior.NONE, () -> {
				File srcQuests = new File(getPluginFolder().getParentFile() + "/GCore_backup_on_v7/data/questcreator_quests_v5");
				if (srcQuests.exists()) {
					File targetQuests = new File(getPluginFolder() + "/data_v6/quests");
					for (File srcFile : srcQuests.listFiles()) {
						if (srcFile.getName().toLowerCase().endsWith(".json")) {
							try {
								// read
								Quest quest = migrateQuestData(null, new FileReader(srcFile));
								// write
								toJson(quest, new File(targetQuests + "/" + quest.getUniqueId() + ".json"));
								// then if successful, save to user quests
								quest.getPlayers().forEach(pl -> userQuests.computeIfAbsent(pl, __ -> CollectionUtils.asList(quest)));
								countMod();
							} catch (Throwable exception) {
								error("Couldn't convert saved quest " + FileUtils.getSimpleName(srcFile) + ", skipping", exception);
							}
						}
					}
				}
			});

			// users
			attemptOperation("converting JSON users board", BackupBehavior.NONE, () -> {
				File srcUsers = new File(getPluginFolder().getParentFile() + "/GCore_backup_on_v7/userdata");
				if (srcUsers.exists()) {
					File targetUsersQC = new File(getPluginFolder() + "/data_v6/users");
					for (File userRoot : srcUsers.listFiles()) {
						File srcUserQC = new File(userRoot + "/questcreator_user.json");
						if (srcUserQC.exists()) {
							try {
								UserQC user = migrateUserData(migrateUserInfo(userRoot.getName()), null, new FileReader(srcUserQC), userQuests);
								toJson(user, new File(targetUsersQC + "/" + user.getUniqueId() + ".json"));
								countMod();
							} catch (Throwable exception) {
								error("Couldn't convert saved user " + FileUtils.getSimpleName(srcUserQC) + ", skipping", exception);
							}
						}
					}
				}
			});
		}
	}

	private Quest migrateQuestData(String fromString, FileReader fromFile) throws Throwable {
		V5Quest v5 = fromString != null ? gson.fromJson(fromString, V5Quest.class) : gson.fromJson(fromFile, V5Quest.class);

		// misc
		List<UUID> players = v5.joinOrder.stream().map(user -> migrateUserInfo(user)).collect(Collectors.toList());

		QuestPath path = new QuestPath();
		if (v5.lastPlayerObject != null) {
			String split[] = v5.lastPlayerObject.split(",");
			path.setLastObject(split[0], split[1]);
		}
		if (v5.followedPath != null) {
			v5.followedPath.forEach(data -> {
				String[] split = data.split(",");
				path.getFollowedPath()
						.add(new QuestPathObject(split[0], split[1], split[2].equalsIgnoreCase("null") ? null : split[2], Long.parseLong(split[3])));
			});
		}

		// branches
		RWLowerCaseHashMap<Branch> currentBranches = new RWLowerCaseHashMap<>(5, 1f);
		v5.currentBranches.forEach((branchId, branch) -> currentBranches.put(branchId, migrateBranch(branchId, branch)));

		// individual branches
		RWHashMap<UUID, RWLowerCaseHashMap<Branch>> currentIndividualBranches = new RWHashMap<>(10, 1f);
		if (v5.currentIndividualBranches != null) {
			v5.currentIndividualBranches.forEach((individual, map) -> {
				RWLowerCaseHashMap<Branch> migrated = new RWLowerCaseHashMap<>(5, 1f);
				map.forEach((branchId, branch) -> migrated.put(branchId, migrateBranch(branchId, branch)));
				currentIndividualBranches.put(migrateUserInfo(individual), migrated);
			});
		}

		// checkpoint
		Checkpoint checkpoint = null;
		if (v5.savedCheckpoint != null) {
			RWHashMap<UUID, Location> savedLocations = null;
			if (v5.savedCheckpoint.savedLocations != null) {
				savedLocations = new RWHashMap<>(10, 1f);
				for (Entry<String, Location> entry : v5.savedCheckpoint.savedLocations.entrySet()) {
					savedLocations.put(migrateUserInfo(entry.getKey()), entry.getValue());
				}
			}

			// branches
			RWLowerCaseHashMap<Branch> savedBranches = null;
			if (v5.savedCheckpoint.savedBranches != null) {
				savedBranches = new RWLowerCaseHashMap<>(5, 1f);
				for (Entry<String, V5ActiveBranch> entry : v5.savedCheckpoint.savedBranches.entrySet()) {
					savedBranches.put(entry.getKey(), migrateBranch(entry.getKey(), entry.getValue()));
				}
			}

			// individual branches
			RWHashMap<UUID, RWLowerCaseHashMap<Branch>> savedIndividualBranches = null;
			if (v5.savedCheckpoint.savedIndividualBranches != null) {
				savedIndividualBranches = new RWHashMap<>(10, 1f);
				for (Entry<String, Map<String, V5ActiveBranch>> entry : v5.savedCheckpoint.savedIndividualBranches.entrySet()) {
					RWLowerCaseHashMap<Branch> migrated = new RWLowerCaseHashMap<>(5, 1f);
					entry.getValue().forEach((branchId, branch) -> migrated.put(branchId, migrateBranch(branchId, branch)));
					savedIndividualBranches.put(migrateUserInfo(entry.getKey()), migrated);
				}
			}

			checkpoint = new Checkpoint(v5.savedCheckpoint.checkpointBranchId, v5.savedCheckpoint.checkpointObjectId, savedLocations,
					v5.savedCheckpoint.savedSpecificLocation, savedBranches, savedIndividualBranches, new RWLowerCaseHashMap<>(5, 1f), new RWHashMap<>(10, 1f));
		}

		// done
		return new Quest(true, v5.uuid, v5.modelId, v5.started, v5.startCause.getMapping(), players, v5.state, v5.pauseTime, v5.lastUpdate, path,
				currentBranches, currentIndividualBranches, new RWLowerCaseHashMap<>(5, 1f), checkpoint, v5.cameraMode, new RWHashMap<>(10, 1f),
				new RWHashSet<>(5), true);
	}

	private Branch migrateBranch(String branchId, V5ActiveBranch branch) {
		// object progression
		RWLowerCaseHashMap<ObjectProgression> progression = new RWLowerCaseHashMap<>(5, 1f);
		branch.activeObject.objectProgression.forEach((objectId, prog) -> {
			String[] split = prog.split(",");
			RWLowerCaseHashMap<RWDoublePair> map = new RWLowerCaseHashMap<>(5, 1f);
			map.put("default", RWDoublePair.of(Double.parseDouble(split[0]), Double.parseDouble(split[1])));
			progression.put(objectId, new ObjectProgression(map));
		});

		// random player valuesCache
		RWLowerCaseHashMap<UUID> randomPlayerCache = new RWLowerCaseHashMap<>(5, 1f);
		if (branch.activeObject.randomOnlyForRolePlayer != null) {
			branch.activeObject.randomOnlyForRolePlayer.forEach((objectId, user) -> randomPlayerCache.put(objectId, migrateUserInfo(user)));
		}

		// done
		return new Branch(branchId, branch.activeObject.objectId, migrateUserInfo(branch.individual), branch.activeObject.hideChat,
				branch.activeObject.waitingTime, branch.activeObject.timeLimit, 0L, new RWLowerCaseLinkedHashMap<>(5, 1f) /* will be recalculated on resume */,
				progression, randomPlayerCache);
	}

	private UserQC migrateUserData(UUID player, String fromString, FileReader fromFile, Map<UUID, List<Quest>> userQuests) throws Throwable {
		V5QCUser v5 = fromString != null ? gson.fromJson(fromString, V5QCUser.class) : gson.fromJson(fromFile, V5QCUser.class);

		// quests
		RWLowerCaseHashMap<UUID> activeQuests = new RWLowerCaseHashMap<>(5, 1f);
		userQuests.getOrDefault(player, EMPTY_QUESTS).forEach(quest -> activeQuests.put(quest.getModelId(), quest.getUniqueId()));

		// history
		RWArrayList<QuestHistoryElement> history = new RWArrayList<>(5);
		if (v5.questHistory != null) {
			for (String serializedElement : v5.questHistory) {
				try {
					String[] split = serializedElement.split("@", -1);
					int version = Integer.parseInt(split[0]);
					if (version == 1) {
						String modelId = split[1];
						long started = Long.parseLong(split[2]);
						long ended = Long.parseLong(split[3]);
						V5StartCause startCause = V5StartCause.valueOf(split[4]);
						V5StopCause stopCause = V5StopCause.valueOf(split[5]);
						QuestEndType endType = QuestEndType.valueOf(split[6]);
						List<QuestPathObject> followedPath = new ArrayList<>();
						if (split.length == 8 && !split[7].isEmpty()) {
							String[] path = split[7].split("-");
							for (String raw : path) {
								String[] pathSplit = raw.split(",");
								followedPath.add(new QuestPathObject(pathSplit[0], pathSplit[1], pathSplit[2].equalsIgnoreCase("null") ? null : pathSplit[2],
										Long.parseLong(pathSplit[3])));
							}
						}
						history.add(0, new QuestHistoryElement(modelId, CollectionUtils.asList(player), followedPath, started, ended, 0L,
								startCause.getMapping(), stopCause.getMapping(), endType));
					}
				} catch (Throwable exception) {
					error("Couldn't convert history element '" + serializedElement + "' for player " + player + ", skipping", exception);
				}
			}
		}

		// pools
		RWLowerCaseHashMap<PoolData> pools = new RWLowerCaseHashMap<>(5, 1f);
		RWLowerCaseHashMap<Integer> tokens = new RWLowerCaseHashMap<>(5, 1f);
		if (v5.poolData != null) {
			for (V5PoolData pool : v5.poolData.values()) {
				RWLowerCaseHashMap<Long> lastFrames = new RWLowerCaseHashMap<>(5, 1f);
				for (Entry<String, V5PoolDataFrame> frame : pool.frames.entrySet()) {
					if (frame.getValue().lastPeriod != null) {
						lastFrames.put(frame.getKey(), frame.getValue().lastPeriod.start);
					}
					if (frame.getValue().tokens != null) {
						frame.getValue().tokens.forEach((modelId, count) -> {
							tokens.compute(modelId, (__, curr) -> curr == null ? count : curr + count);
						});
					}
				}
				pools.put(pool.poolId, new PoolData(lastFrames, 0));
			}
		}

		// variables
		RWLowerCaseHashMap<String> variables = new RWLowerCaseHashMap<>(5, 1f);
		if (v5.variables != null) {
			variables.putAll(v5.variables);
		}
		return new UserQC(player, activeQuests, new RWArrayList(0), new RWLowerCaseHashMap<>(5, 1f), new RWLowerCaseHashMap<>(5, 1f),
				new RWLowerCaseArrayList(0), new QuestHistory(history), new QuestPools(pools, tokens), variables, new RWLowerCaseHashMap<>(5, 1f),
				v5.journalToggle, true, v5.actionbarToggle, v5.bossbarToggle, v5.scoreboardToggle, true);
	}

	private UUID migrateUserInfo(String userInfo) {
		if (userInfo == null) { // might happen
			return null;
		}
		int index = userInfo.indexOf('_');
		return UUID.fromString(index == -1 ? userInfo : userInfo.substring(0, index));
	}

	private ItemStack migrateItemStack(String serialized) {
		if (serialized == null || serialized.equals("null")) {
			return null;
		}
		ItemStack item = null;
		String[] serializedItemStack = serialized.split(":::");
		for (String itemInfo : serializedItemStack) {
			String[] itemAttribute = itemInfo.split("@@@");
			if (itemAttribute[0].equals("t")) {
				Mat mat = Mat.firstFromIdOrDataName(itemAttribute[1]).orElse(null);
				if (mat == null) {
					return null;
				}
			} else if (itemAttribute[0].equals("dr") && item != null) {
				item.setDurability(Short.valueOf(itemAttribute[1]));
			} else if (itemAttribute[0].equals("d") && item != null && !Version.ATLEAST_1_13) {
				try {
					item.setData(new MaterialData(item.getType(), Byte.valueOf(itemAttribute[1])));
				} catch (Throwable exception) {
				}
			} else if (itemAttribute[0].equals("a") && item != null) {
				item.setAmount(Integer.valueOf(itemAttribute[1]));
			} else if (itemAttribute[0].equals("e") && item != null) {
				item.addUnsafeEnchantment(Enchantment.getByName(itemAttribute[1]), Integer.valueOf(itemAttribute[2]));
			} else if (itemAttribute[0].equals("o") && item != null) {
				ItemMeta meta = item.getItemMeta();
				((SkullMeta) meta).setOwner(itemAttribute[1]);
				item.setItemMeta(meta);
			} else if (itemAttribute[0].equals("eff") && item != null) {
				ItemMeta meta = item.getItemMeta();
				((PotionMeta) meta).addCustomEffect(
						new PotionEffect(PotionEffectType.getByName(itemAttribute[1]), Integer.parseInt(itemAttribute[2]), Integer.parseInt(itemAttribute[3])),
						true);
				item.setItemMeta(meta);
			} else if (itemAttribute[0].equals("n") && item != null) {
				ItemMeta meta = item.getItemMeta();
				meta.setDisplayName(itemAttribute[1]);
				item.setItemMeta(meta);
			} else if (itemAttribute[0].equals("l") && item != null) {
				ItemMeta meta = item.getItemMeta();
				List<String> lore = new ArrayList<String>();
				for (int i = 1; i < itemAttribute.length; i++) {
					lore.add(itemAttribute[i]);
				}
				meta.setLore(lore);
				item.setItemMeta(meta);
			} else if (itemAttribute[0].equals("nbt") && item != null) {
				String nbtString = itemAttribute[1];
				try {
					NBTItem nbtItem = new NBTItem(item,
							new NBTCompound(null, "root", 0,
									(nbtString.toLowerCase().startsWith("custom:") ? MigrationV8Config.PARSE_MOJANGSON : MigrationV8Config.UNSERIALIZE_NBT)
											.process(nbtString)).getTag());
					item = nbtItem.getModifiedItem();
				} catch (Throwable exception) {
					error("Couldn't migrate item nbt '" + nbtString + "'", exception);
				}
			}
		}
		return item;
	}

	private void toJson(Object object, File file) throws IOException {
		file.getParentFile().mkdirs();
		FileUtils.reset(file);
		try (FileWriter writer = new FileWriter(file)) {
			prettyGson.toJson(object, writer);
		}
	}

}
