package com.guillaumevdn.questcreator.migration.v6_5;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.MigrationNextMinor;
import com.guillaumevdn.gcore.migration.v8_5.MigrationV8_5;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6_5 extends MigrationNextMinor {

	public MigrationV6_5() {
		super(QuestCreator.inst(), "data_v6", 6, 5);
	}

	private final Map<String, String> TYPES = CollectionUtils.asMap(
			"GUI", "QC_GUI",
			"GUI_POINTS_RANKING", "QC_GUI_POINTS_RANKING",
			"GUI_ACTIVE_QUESTS", "QC_GUI_ACTIVE_QUESTS",
			"POINTS_RANKING_SELF", "QC_POINTS_RANKING",
			"TOGGLE_SETTING", "QC_TOGGLE_SETTING",
			"QUESTS", "QC_QUESTS",
			"QUEST_QUEUE", "QC_QUEST_QUEUE"
			);

	private Map<String, Map<String, String>> GUIS = CollectionUtils.asMap(
			"SYSTEM_coop_leader", CollectionUtils.asMap("SRC_PATH", "coop_gui_leader", "DEFAULT_NAME", "&dCoop : {quest}",
					"item_disband", "disband",
					"item_invite", "invite",
					"item_start", "start"
					),
			"SYSTEM_coop_coop", CollectionUtils.asMap("SRC_PATH", "coop_gui_coop", "DEFAULT_NAME", "&dCoop : {quest}",
					"item_leave", "leave"
					),
			"SYSTEM_select_model", CollectionUtils.asMap("SRC_PATH", "model_select_gui", "DEFAULT_NAME", "&dSelect a quest"),
			"SYSTEM_select_pool", CollectionUtils.asMap("SRC_PATH", "pool_select_gui", "DEFAULT_NAME", "&dSelect a pool"),
			"SYSTEM_activator_start_confirm", CollectionUtils.asMap("SRC_PATH", "activator_start_confirm_gui", "DEFAULT_NAME", "&dStart a quest",
					"item_yes", "confirm",
					"item_no", "cancel"
					),
			"SYSTEM_diverge", CollectionUtils.asMap("SRC_PATH", "diverge_gui", "DEFAULT_NAME", "&dMake a choice")
			);

	@Override
	protected void doMigrate() throws Throwable {
		// migrate gui item types
		attemptDirectYMLFilesOperation("renaming gui item types", "gui", BackupBehavior.RESTORE, new File(getPluginFolder() + "/guis"), config -> {
			for (String contentId : config.readKeysForSection("contents")) {
				String path = "contents." + contentId;
				String type = config.readString(path + ".type", "/");
				String newType = TYPES.get(type);
				if (newType != null) {
					config.write(path + ".type", newType);
					countMod();
					log("> Renamed setting " + path + ".type from " + type + " to " + newType);
				}
			}
		});
		// migrate new GUIs files
		YMLConfiguration config = getPlugin().loadConfigurationFile("config.yml");
		for (String guiId : GUIS.keySet()) {
			if (!getPlugin().getDataFile("guis/" + guiId + ".yml").exists()) {
				Map<String, String> data = GUIS.get(guiId);
				String srcPath = data.remove("SRC_PATH");
				String defaultName = data.remove("DEFAULT_NAME");
				MigrationV8_5.migrateGUIToOwnFile(this, config, srcPath, "guis/" + guiId + ".yml", data, defaultName, (src, target) -> {
					if (guiId.equals("SYSTEM_activator_start_confirm")) {
						List<String> lore = src.readStringList("activator_start_confirm_gui.item_yes.lore", new ArrayList<>());
						lore.add("{controls}");
						target.write("contents.confirm.lore", lore);
					} else if (guiId.equals("SYSTEM_coop_coop")) {
						target.write("item_player_leader_name", src.readString("coop_gui_coop.item_player_leader_name", "&d{player} (leader)"));
						target.write("item_player_leader_lore", src.readStringList("coop_gui_coop.item_player_leader_lore", new ArrayList<>()));
						target.write("item_player_coop_name", src.readString("coop_gui_coop.item_player_coop_name", "&d{player}"));
						target.write("item_player_coop_lore", src.readStringList("coop_gui_coop.item_player_coop_lore", new ArrayList<>()));
					}
				});
			}
		}
	}

}
