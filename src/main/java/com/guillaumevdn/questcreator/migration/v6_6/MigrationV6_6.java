package com.guillaumevdn.questcreator.migration.v6_6;

import java.io.File;

import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_6 extends MigrationNextMinor {

	public MigrationV6_6() {
		super(QuestCreator.inst(), "data_v6", 6, 6);
	}

	@Override
	protected void doMigrate() throws Throwable {
		// migrate progress_conditions.fail_goto
		attemptDirectYMLFilesOperation("renaming progress_conditions.fail_goto in quest models", "model", BackupBehavior.RESTORE,
				new File(getPluginFolder() + "/quest_models"), config -> {
					for (String branchId : config.readKeysForSection("branches")) {
						for (String objectId : config.readKeysForSection("branches." + branchId + ".objects")) {
							String path = "branches." + branchId + ".objects." + objectId;
							// progress_conditions.fail_goto
							String failGoto = config.readString(path + ".progress_conditions.fail_goto", null);
							if (failGoto != null) {
								config.write(path + ".progress_conditions_fail_goto", failGoto);
								config.write(path + ".progress_conditions.fail_goto", null);
								countMod();
								log("> Renamed setting " + path + ".progress_conditions.fail_goto to " + path + ".progress_conditions_fail_goto");
							}
						}
					}
				});
	}

}
