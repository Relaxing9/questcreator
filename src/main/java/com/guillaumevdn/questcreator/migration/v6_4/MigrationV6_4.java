package com.guillaumevdn.questcreator.migration.v6_4;

import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.migration.v6_3.MigrationV6_3;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_4 extends MigrationNextMinor {

	public MigrationV6_4() {
		super(QuestCreator.inst(), "data_v6", 6, 4);
	}

	@Override
	protected void doMigrate() throws Throwable {
		// migrate MythicMobs (again, since it failed last time)
		MigrationV6_3.migrateMythicMobs(this);
	}

}
