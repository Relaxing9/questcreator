package com.guillaumevdn.questcreator.migration.v6_2;

import java.io.File;

import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_2 extends MigrationNextMinor {

	public MigrationV6_2() {
		super(QuestCreator.inst(), "data_v6", 6, 2);
	}

	@Override
	protected void doMigrate() throws Throwable {
		// migrate conditions (every file in QC)
		attemptDirectYMLFilesOperation("fixing items 'amount' to 'goal' in conditions", "file", BackupBehavior.RESTORE, getPluginFolder(),
				config -> fixConditions(config, ""));

		// migrate models
		attemptDirectYMLFilesOperation("fixing items 'amount' to 'goal' in quest models", "model", BackupBehavior.RESTORE,
				new File(getPluginFolder() + "/quest_models"), config -> {
					for (String branchId : config.readKeysForSection("branches")) {
						for (String objectId : config.readKeysForSection("branches." + branchId + ".objects")) {
							fixAmountToGoal(config, "branches." + branchId + ".objects." + objectId + ".items_needed.items");
						}
					}
				});
	}

	private void fixConditions(YMLConfiguration config, String sectionPath) {
		for (String key : config.readKeysForSection(sectionPath)) {
			if (config.readString("type", "NONE").equals("INVENTORY_FREE_FOR_ITEMS")) {
				fixAmountToGoal(config, sectionPath + "." + key + ".items");
			} else if (config.readString("type", "NONE").equals("ITEMS")) {
				fixAmountToGoal(config, sectionPath + "." + key + ".items.items");
			} else {
				fixConditions(config, sectionPath + "." + key);
			}
		}
	}

	private void fixAmountToGoal(YMLConfiguration config, String parentPath) {
		for (String key : config.readKeysForSection(parentPath)) {
			String objPath = parentPath + "." + key;
			String amount = config.readString(objPath + ".amount", null);
			if (amount != null) {
				if (config.contains(objPath + ".goal")) {
					error("Couldn't fix item match numbers at path " + objPath + " in file " + config.getLogFilePath()
							+ " because there's both 'amount' and 'goal' ; please fix it manually, there should only be a 'goal' setting");
				} else {
					config.write(objPath + ".goal", amount);
					config.write(objPath + ".amount", null);
					countMod();
					log("> Renamed setting " + objPath + ".amount to " + objPath + ".goal");
				}
			}
		}
	}

}
