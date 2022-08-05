package com.guillaumevdn.questcreator.migration.v6_21;

import java.util.List;
import java.util.Map;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_21 extends MigrationNextMinor {

	public MigrationV6_21() {
		super(QuestCreator.inst(), "data_v6", 6, 21);
	}

	private static final Map<String, List<String>> OBJECTIVES_TYPES = CollectionUtils.asMap(
			"items", CollectionUtils.asList("PLAYER_ITEMS_", "PLAYER_CITIZENS_NPC_DELIVER_ITEMS", "PLAYER_GCORE_NPC_DELIVER_ITEMS"),
			"blocks", CollectionUtils.asList("PLAYER_BLOCKS_", "PLAYER_SUPERIORSKYBLOCK_ISLAND_BLOCKS_HAVE", "PLAYER_TOKENENCHANT_BLOCKS_EXPLODE"),
			"entities", CollectionUtils.asList("PLAYER_ENTITIES_", "SERVER_ENTITIES_"),
			"bosses", CollectionUtils.asList("PLAYER_BOSS_", "SERVER_BOSS_"),
			"fishes", CollectionUtils.asList("PLAYER_DREAMFISH_"),
			"mobs", CollectionUtils.asList("PLAYER_MYTHICMOBS_", "SERVER_MYTHICMOBS_")
			);

	@Override
	protected void doMigrate() throws Throwable {
		attemptDirectYMLFilesOperation("converting 'goals' options from their different named forms", "file", BackupBehavior.RESTORE, getPluginFolder(), config -> {
			renameObjectives(config, "");
		});
	}

	private void renameObjectives(YMLConfiguration config, String sectionPath) {
		for (String key : config.readKeysForSection(sectionPath)) {
			String type = config.readString(sectionPath + ".type", null);
			boolean replaced = false;
			if (type != null && !type.equals("PLAYER_ITEMS_REQUIRE") /* those are ItemsNeeded, don't change, it's actually 'items' */) {
				for (String setting : OBJECTIVES_TYPES.keySet()) {
					if (config.contains(sectionPath + "." + setting)) {
						if (OBJECTIVES_TYPES.get(setting).stream().anyMatch(str -> type.startsWith(str))) {
							config.move(sectionPath + "." + setting, sectionPath + ".goals");
							countMod();
							replaced = true;
							log("> Renamed setting " + sectionPath + "." + setting + " to .goals");
							break;
						}
					}
				}
			}
			if (!replaced) {
				renameObjectives(config, sectionPath + "." + key);
			}
		}
	}

}
