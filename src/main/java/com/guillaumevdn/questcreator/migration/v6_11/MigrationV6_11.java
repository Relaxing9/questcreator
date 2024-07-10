package com.guillaumevdn.questcreator.migration.v6_11;

import java.io.File;
import java.util.List;

import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_11 extends MigrationNextMinor {

	public MigrationV6_11() {
		super(QuestCreator.inst(), "data_v6", 6, 11);
	}

	@Override
	protected void doMigrate() throws Throwable {
		// fix default NL file formatting issue
		attemptOperation("fixing default nl_NL language file formatting mistake", BackupBehavior.RESTORE, () -> {
			try {
				FileUtils.delete(QuestCreator.inst().getDataFile("data_v6/default_texts/"));
				QuestCreator.inst().loadConfigurationFile("texts/nl_NL/questcreator_editor.yml");
			} catch (Throwable ignored) {
				countMod();
				FileUtils.delete(QuestCreator.inst().getDataFile("texts/nl_NL/"));
			}
		});
		// migrate bosses
		attemptDirectYMLFilesOperation("renaming boss settings for PLAYER_BOSS_KILL/SERVER_BOSS_SPAWN in quest models", "model", BackupBehavior.RESTORE,
				new File(getPluginFolder() + "/quest_models"), config -> {
					for (String branchId : config.readKeysForSection("branches")) {
						for (String objectId : config.readKeysForSection("branches." + branchId + ".objects")) {
							String path = "branches." + branchId + ".objects." + objectId;
							// boss for PLAYER_BOSS_KILL and SERVER_BOSS_SPAWN
							String type = config.readString(path + ".type", "no");
							if (type.equalsIgnoreCase("PLAYER_BOSS_KILL") || type.equalsIgnoreCase("SERVER_BOSS_SPAWN")) {
								for (String objective : config.readKeysForSection("bosses")) {
									String subPath = path + ".bosses." + objective;
									List<String> boss = config.readStringList(subPath + ".boss", null);
									if (boss != null) {
										config.write(subPath + ".bosses", boss);
										config.write(subPath + ".boss", null);
										countMod();
										log("> Renamed setting " + subPath + ".boss to " + subPath + ".bosses");
									}
								}
							}
						}
					}
				});
		// migrate position type WORLDS (every file in QC)
		attemptDirectYMLFilesOperation("renaming position type WORLD to WORLDS", "file", BackupBehavior.RESTORE, getPluginFolder(),
				config -> fixPositions(config, ""), "questcreator.yml", "questcreator_editor.yml"); // ignore texts
	}

	private void fixPositions(YMLConfiguration config, String sectionPath) {
		for (String key : config.readKeysForSection(sectionPath)) {
			if (config.readString("type", "no").equals("WORLD")) {
				config.write(sectionPath + ".type", "WORLDS");
				countMod();
				log("> Renamed setting " + sectionPath + ".type from WORLD to WORLDS");
				// rename worlds
				List<String> world = config.readStringList(sectionPath + ".world", null);
				if (world != null) {
					config.write(sectionPath + ".worlds", world);
					config.write(sectionPath + ".world", null);
					countMod();
					log("> Renamed setting " + sectionPath + ".world to " + sectionPath + ".worlds");
				}
			} else {
				fixPositions(config, sectionPath + "." + key);
			}
		}
	}

}
