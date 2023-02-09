package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.io.IOException;

import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Groups {

	static void migrateGroup(Migration migration, YMLMigrationReading src, String o, YMLMigrationWriting target) throws IOException {
		target.write("max_concurrent", src.readString(o + ".max_concurrent", "1"));
		target.write("execution_order", src.readString(o + ".execution_order", "true"));
		migration.countMod();
	}

}
