package com.guillaumevdn.questcreator.migration.v6_14;

import java.io.File;
import java.util.List;
import java.util.Map;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_14 extends MigrationNextMinor {

	public MigrationV6_14() {
		super(QuestCreator.inst(), "data_v6", 6, 14);
	}

	private static final List<String> GUIS = CollectionUtils.asList("SYSTEM_active_quests", "SYSTEM_ranking");
	private static final Map<String, String> GUI_TYPES = CollectionUtils.asMap("SYSTEM_active_quests", "CHEST_3_ROW", "SYSTEM_ranking", "CHEST_6_ROW");
	private static final Map<String, String> GUI_NAMES_PATHS = CollectionUtils.asMap("SYSTEM_active_quests", "guiActiveQuestsName", "SYSTEM_ranking",
			"guiRankingName");
	private static final Map<String, List<String>> GUI_NAMES_DEFAULT = CollectionUtils.asMap("SYSTEM_active_quests", CollectionUtils.asList("§dActive quests"),
			"SYSTEM_ranking", CollectionUtils.asList("§dQuests ranking"));

	@Override
	protected void doMigrate() throws Throwable {
		File defaultFile = new File(getPlugin().getDefaultTextsFolder() + "/questcreator.yml");
		File langFile = new File(getPlugin().getDataFolder() + "/texts/" + ConfigGCore.langId + "/questcreator.yml");
		Optional<YMLConfiguration> langConfig = Optional.of(langFile.exists() ? new YMLConfiguration(getPlugin(), langFile)
				: (defaultFile.exists() ? new YMLConfiguration(getPlugin(), defaultFile) : null));
		// migrate GUIs
		for (final String guiId : GUIS) {
			{
				final String targetFile = "guis/" + guiId + ".yml";
				if (!getPlugin().getDataFile(targetFile).exists())
					attemptOperation("convert GUI to file " + targetFile, BackupBehavior.RESTORE, () -> {
						// type and name
						YMLConfiguration gui = getPlugin().loadConfigurationFile(targetFile);
						gui.write("type", GUI_TYPES.get(guiId));
						gui.write("name",
								langConfig.ifPresentMap(lang -> lang.readStringList(GUI_NAMES_PATHS.get(guiId), null)).orElse(GUI_NAMES_DEFAULT.get(guiId)));
						// ranking items
						if (guiId.equals("SYSTEM_ranking")) {
							gui.write("item_ranked_name",
									langConfig.ifPresentMap(lang -> lang.readString("guiRankingItemRankedName", null)).orElse("&6{player}"));
							gui.write("item_ranked_lore", langConfig.ifPresentMap(lang -> lang.readStringList("guiRankingItemRankedLore", null))
									.orElse(CollectionUtils.asList("&e{points} &7point{plural}", "&7Rank &e{rank} &7in category &e{category}")));
							gui.write("item_unranked_name",
									langConfig.ifPresentMap(lang -> lang.readString("guiRankingItemUnrankedName", null)).orElse("&a{player}"));
							gui.write("item_unranked_lore", langConfig.ifPresentMap(lang -> lang.readStringList("guiRankingItemUnrankedLore", null))
									.orElse(CollectionUtils.asList("&e0 &7point{plural}", "&7Unranked in category &e{category}")));
						}
						// save files
						gui.save();
						countMod();
					});
			}
		}
	}

}
