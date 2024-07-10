package com.guillaumevdn.questcreator.migration.v6_7;

import java.io.File;
import java.util.List;

import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_7 extends MigrationNextMinor {

	public MigrationV6_7() {
		super(QuestCreator.inst(), "data_v6", 6, 7);
	}

	@Override
	protected void doMigrate() throws Throwable {
		// migrate projectile_types
		attemptDirectYMLFilesOperation("renaming projectile_type for PLAYER_SHOOT_PROJECTILE in quest models", "model", BackupBehavior.RESTORE,
				new File(getPluginFolder() + "/quest_models"), config -> {
					for (String branchId : config.readKeysForSection("branches")) {
						for (String objectId : config.readKeysForSection("branches." + branchId + ".objects")) {
							String path = "branches." + branchId + ".objects." + objectId;
							// projectile_types for PLAYER_SHOOT_PROJECTILE
							if (config.readString(path + ".type", "no").equalsIgnoreCase("PLAYER_SHOOT_PROJECTILE")) {
								List<String> projTypes = config.readStringList(path + ".projectile_type", null);
								if (projTypes != null) {
									config.write(path + ".projectile_types", projTypes);
									config.write(path + ".projectile_type", null);
									countMod();
									log("> Renamed setting " + path + ".projectile_type to " + path + ".projectile_types");
								}
							}
						}
					}
				});
	}

}
