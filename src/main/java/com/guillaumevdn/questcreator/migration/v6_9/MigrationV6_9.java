package com.guillaumevdn.questcreator.migration.v6_9;

import java.io.File;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.collection.LowerCaseHashSet;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_9 extends MigrationNextMinor {

	public MigrationV6_9() {
		super(QuestCreator.inst(), "data_v6", 6, 9);
	}

	private static final LowerCaseHashSet ids = CollectionUtils.asLowercaseSet("start", "invite", "disband", "confirm", "cancel", "leave");

	@Override
	protected void doMigrate() throws Throwable {
		// make sure that control items in SYSTEM GUIs are persistent
		attemptDirectYMLFilesOperation("making sure that control items in SYSTEM GUIs are persistent", "gui", BackupBehavior.RESTORE,
				new File(getPluginFolder() + "/guis"), config -> {
					for (String contentId : config.readKeysForSection("contents")) {
						if (ids.contains(contentId) && !config.readBoolean("contents." + contentId + ".persistent", false)) {
							config.write("contents." + contentId + ".persistent", true);
							countMod();
						}
					}
				});
	}

}
