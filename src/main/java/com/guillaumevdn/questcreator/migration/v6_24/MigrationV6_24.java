package com.guillaumevdn.questcreator.migration.v6_24;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.gcore.migration.v8_24.MigrationV8_24;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_24 extends MigrationNextMinor {

	public MigrationV6_24() {
		super(QuestCreator.inst(), "data_v6", 6, 24);
	}

	@Override
	protected void doMigrate() throws Throwable {
		attemptDirectYMLFilesOperation("migrate global objects references", "file", BackupBehavior.RESTORE, getPluginFolder(),
				config -> migrateGlobalReferences(config, ""));

		MigrationV8_24.migrateRequiredContentItems(this, "guis/SYSTEM_activator_start_confirm.yml",
				CollectionUtils.asMap("contents.confirm", "item_confirm", "contents.cancel", "item_cancel"));
		MigrationV8_24.migrateRequiredContentItems(this, "guis/SYSTEM_coop_coop.yml", CollectionUtils.asMap("contents.leave", "item_leave"));
		MigrationV8_24.migrateRequiredContentItems(this, "guis/SYSTEM_coop_leader.yml",
				CollectionUtils.asMap("contents.disband", "item_disband", "contents.invite", "item_invite", "contents.start", "item_start"));

		// this also created a backup : we added compact nested maps to the YAML reader, some people might have some weird
		// configs so a backup is always welcome
	}

	private void migrateGlobalReferences(YMLConfiguration config, String sectionPath) {
		for (String key : config.readKeysForSection(sectionPath)) {
			if (key.startsWith("global@")) {
				config.write(sectionPath + "." + key, null);
				if (config.contains(sectionPath + "." + key + ".goto")) {
					config.write(sectionPath + "." + key.replace('@', '_'), key + " goto: " + config.readString(sectionPath + "." + key + ".goto", null)); // global
																																							// object
																																							// with
																																							// local
																																							// goto
				} else {
					config.write(sectionPath + "." + key.replace('@', '_'), key); // global reference with no local settings
				}
				countMod();
				log("> Normalized reference " + sectionPath + "." + key + " to value " + config.readString(sectionPath + "." + key.replace('@', '_'), null));
			} else {
				migrateGlobalReferences(config, sectionPath + "." + key);
			}
		}
	}

}
