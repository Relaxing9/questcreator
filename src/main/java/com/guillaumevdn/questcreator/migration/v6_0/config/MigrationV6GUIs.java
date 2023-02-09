package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6GUIs {

	static void migrateGUI(Migration migration, YMLMigrationReading src, YMLMigrationWriting target) throws Throwable {
		// name/type
		target.write("name", src.readString("name", null));
		int size = src.readInteger("size", 54);
		if (size < 9 || size > 54 || size % 9 != 0) size = 54;
		target.write("type", "CHEST_" + ((int) (size / 9)) + "_ROW");

		// show status
		List<QuestStatus> showStatus = new ArrayList<>();
		for (QuestStatus status : QuestStatus.values()) {
			if (src.readBoolean("quests.show_" + status.name().toLowerCase(), true)) {
				showStatus.add(status);
			}
		}
		target.write("show_status", showStatus);

		// quests
		if (!src.isConfigurationSection("quests")) {
			List<String> quests = src.readStringList("quests", null);
			if (quests != null) {
				target.write("quests", quests);
			}
		}

		// content
		for (String key : src.readKeysForSection("content")) {
			String o = "content." + key;
			String n = "contents." + key;
			// type
			String rawType = src.readString(o + ".type", null);
			if (rawType == null || rawType.equalsIgnoreCase("NONE")) {
				iconSlotAndCommands(migration, src, o, target, n, size);
			}
			else {
				String[] split = rawType.split(" ");
				String type = split[0].toUpperCase();
				if (type.equals("QUEST")) {
					if (split.length >= 2) {
						target.write(n + ".type", "QC_QUESTS");
						target.write(n + ".quests", CollectionUtils.asList(split[1]));
						iconSlotAndCommands(migration, src, o, target, n, size);
					}
				}
				else if (type.equals("MULTIPLE_QUESTS")) {
					if (split.length >= 2) {
						target.write(n + ".type", "QC_QUESTS");
						target.write(n + ".quests", CollectionUtils.asList(split[1].split(",")));
						iconSlotAndCommands(migration, src, o, target, n, size);
					}
				}
				else if (type.equals("GUI")) {
					if (split.length >= 2) {
						target.write(n + ".type", "QC_GUI");
						target.write(n + ".gui", split[1].replace("main_gui", "main"));
						iconSlotAndCommands(migration, src, o, target, n, size);
					}
				}
				else if (type.equals("GUI_ACTIVE_QUESTS")) {
					target.write(n + ".type", "QC_GUI_ACTIVE_QUESTS");
					iconSlotAndCommands(migration, src, o, target, n, size);
				}
				else if (type.equals("GUI_QUEST_POINTS_RANKING")) {
					if (split.length >= 2) {
						target.write(n + ".type", "QC_GUI_POINTS_RANKING");
						target.write(n + ".category", split[1]);
						iconSlotAndCommands(migration, src, o, target, n, size);
					}
				}
				else {
					migration.error("Item type " + type + " doesn't exist anymore, skipping");
				}
			}
		}

		// done, save
		migration.countMod();
	}

	private static void iconSlotAndCommands(Migration migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n, int size) {
		// icon and slot
		MigrationV8Config.migrateItem(migration, src, o + ".item", target, n + ".icon", true);
		int slot = src.readInteger(o + ".item.slot", -1);
		if (slot >= 0 && slot < size) {
			target.write(n + ".locations", CollectionUtils.asList("" + slot));
		}
		// commands
		List<String> commands = src.readStringList(o + ".commands", null);
		if (commands != null) {
			target.write(n + ".override_clicks.DEFAULT", "COMMANDS_AS_SERVER " + StringUtils.toTextString(",", commands));
		}
	}

}
