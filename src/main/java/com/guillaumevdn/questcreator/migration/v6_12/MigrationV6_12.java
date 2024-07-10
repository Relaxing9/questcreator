package com.guillaumevdn.questcreator.migration.v6_12;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_12 extends MigrationNextMinor {

	public MigrationV6_12() {
		super(QuestCreator.inst(), "data_v6", 6, 12);
	}

	@Override
	protected void doMigrate() throws Throwable {
		// migrate old quests option to a single item with all quests
		attemptDirectYMLFilesOperation("converting option 'quests' to an regular QC_QUESTS content item with option ONE_ITEM_PER_LOCATION", "gui",
				BackupBehavior.RESTORE, new File(getPluginFolder() + "/guis"), config -> {
					List<String> quests = config.readStringList("quests", null);
					if (quests != null && !quests.isEmpty()) {
						String path = "contents.CONVERTED_OLD_QUESTS_OPTION";
						if (config.contains(path)) { // come on, really ?
							path += "_" + StringUtils.generateRandomAlphanumericString(5);
						}
						config.write(path + ".type", "QC_QUESTS");
						config.write(path + ".quests", quests);
						config.write(path + ".mode", "ONE_ITEM_PER_LOCATION");
						config.write(path + ".locations", NumberUtils.rangeStream(0, 53).map(i -> "" + i).collect(Collectors.toList()));
						config.write("quests", null);
						countMod();
					}
				});
	}

}
