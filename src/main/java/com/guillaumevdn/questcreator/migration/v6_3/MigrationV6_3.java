package com.guillaumevdn.questcreator.migration.v6_3;

import java.io.File;
import java.util.List;

import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_3 extends MigrationNextMinor {

	public MigrationV6_3() {
		super(QuestCreator.inst(), "data_v6", 6, 3);
	}

	@Override
	protected void doMigrate() throws Throwable {
		// migrate MythicMobs
		migrateMythicMobs(this);
		// migrate names
		attemptDirectYMLFilesOperation("fixing short/long names in quest models", "model", BackupBehavior.RESTORE,
				new File(getPluginFolder() + "/quest_models"), config -> {
					for (String branchId : config.readKeysForSection("branches")) {
						for (String objectId : config.readKeysForSection("branches." + branchId + ".objects")) {
							String path = "branches." + branchId + ".objects." + objectId;
							// short_name to name_short
							String shortName = config.readString(path + ".short_name", null);
							if (shortName != null) {
								if (config.contains(path + ".name_short")) {
									error("Couldn't fix objective name at path " + path + " in file " + config.getLogFilePath()
											+ " because there's both 'short_name' and 'name_short' ; please fix it manually, there should only be a 'name_short' setting");
								} else {
									config.write(path + ".name_short", shortName);
									config.write(path + ".short_name", null);
									countMod();
									log("> Renamed setting " + path + ".short_name to " + path + ".name_short");
								}
							}
							// long_name to name_long
							String longName = config.readString(path + ".long_name", null);
							if (longName != null) {
								if (config.contains(path + ".name_long")) {
									error("Couldn't fix objective name at path " + path + " in file " + config.getLogFilePath()
											+ " because there's both 'long_name' and 'name_long' ; please fix it manually, there should only be a 'name_long' setting");
								} else {
									config.write(path + ".name_long", longName);
									config.write(path + ".long_name", null);
									countMod();
									log("> Renamed setting " + path + ".long_name to " + path + ".name_long");
								}
							}
						}
					}
				});
	}

	public static void migrateMythicMobs(Migration migration) throws Throwable {
		migration.attemptDirectYMLFilesOperation("fixing MythicMobs objectives in quest models", "model", BackupBehavior.RESTORE,
				new File(migration.getPluginFolder() + "/quest_models"), config -> {
					for (String branchId : config.readKeysForSection("branches")) {
						for (String objectId : config.readKeysForSection("branches." + branchId + ".objects")) {
							String path = "branches." + branchId + ".objects." + objectId;
							// mythicmobs object
							if (config.readString(path + ".type", "/").toUpperCase().contains("MYTHICMOBS")) {
								for (String obj : config.readKeysForSection(path + ".mobs")) {
									String objPath = path + ".mobs." + obj;
									List<String> mob = config.readStringList(objPath + ".mob", null);
									if (mob != null) {
										if (config.contains(objPath + ".mobs")) {
											migration.error("Couldn't fix MythicMobs objective at path " + path + " in file " + config.getLogFilePath()
													+ " because there's both 'mob' and 'mobs' ; please fix it manually, there should only be a 'mobs' setting");
										} else {
											config.write(objPath + ".mobs", mob);
											config.write(objPath + ".mob", null);
											migration.countMod();
											migration.log("> Renamed setting " + objPath + ".mob to " + objPath + ".mobs");
										}
									}
								}
							}
						}
					}
				});
	}

}
