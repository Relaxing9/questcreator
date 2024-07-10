package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Conditions {

	static void migrateGlobalCondition(MigrationV6Config migration, YMLMigrationReading src, String o, YMLMigrationWriting target) throws IOException {
		migrateCondition(migration, src, o, target, "");
	}

	static void migrateCondition(MigrationV6Config migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		String onlyForRole = src.readString(o + ".only_for_role", null);
		if (onlyForRole != null) {
			target.write(n + ".actor_restriction", "ROLE " + (onlyForRole.equals("LEADER") ? "LEADER" : "COOP"));
		}

		target.write(n + ".must_take", src.readStringList(o + ".take_after_completion", null));
		target.write(n + ".error_message", src.readStringList(o + ".error_message", null));

		String type = src.readString(o + ".type", null);
		if (type != null) {
			if (type.equals("DAY_OF_WEEK")) {
				target.write(n + ".type", "TIME_IN_WEEK");
				target.write(n + ".start.day_of_week", src.readString(o + ".start_day", null));
				target.write(n + ".start.hour", 0);
				target.write(n + ".start.minute", 0);
				target.write(n + ".end.day_of_week", src.readString(o + ".end_day", null));
				target.write(n + ".end.hour", 23);
				target.write(n + ".end.minute", 59);
			} else if (type.equals("GAME_TIME")) {
				target.write(n + ".type", "GAME_TIME");
				target.write(n + ".end_ticks", src.readString(o + ".start_ticks", null));
				target.write(n + ".end_ticks", src.readString(o + ".end_ticks", null));
			} else if (type.equals("ITEMS")) {
				target.write(n + ".type", "ITEMS");
				List<String> itemKeys = src.readKeysForSection(o + ".items");
				target.write(n + ".items.count", src.readString(o + ".operation", "HAS").equalsIgnoreCase("HAS_NOT") ? 0 : itemKeys.size());
				for (String key : itemKeys) {
					MigrationV6Config.migrateItemMatch(migration, src, o + ".items." + key, target, n + ".items.items." + key, null);
				}
			} else if (type.equals("LOCATION")) {
				target.write(n + ".type", "POSITION");
				MigrationV6Config.migratePosition(src, o + ".location", target, n + ".position", true);
			} else if (type.equals("MONEY")) {
				target.write(n + ".type", "LOGIC_MONEY");
				target.write(n + ".currency", "VAULT");
				target.write(n + ".logic", "{money} >= " + src.readString(o + ".amount", "1.0"));
			} else if (type.equals("PERMISSION")) {
				target.write(n + ".type", "PERMISSION");
				target.write(n + ".permission", src.readString(o + ".permission", null));
			} else if (type.equals("QUEST_COMPLETED")) {
				target.write(n + ".type", "QUEST_COMPLETED");
				target.write(n + ".model", src.readString(o + ".quest", null));
				if (src.contains(o + ".end_type")) {
					target.write(n + ".end_types", src.readStringList(o + ".end_type", null));
				}
				target.write(n + ".amount", src.readString(o + ".amount", null));
			} else if (type.equals("QUEST_COMPLETED_TIME")) {
				target.write(n + ".type", "QUEST_COMPLETED");
				target.write(n + ".model", src.readString(o + ".quest", null));
				if (src.contains(o + ".end_type")) {
					target.write(n + ".end_types", src.readStringList(o + ".end_type", null));
				}
				target.write(n + ".in_time", MigrationV8Config.secondsToDuration(src.readString(o + ".max_delay", null)));
			} else if (type.equals("QUEST_PLAYERS")) {
				target.write(n + ".type", "QUEST_PLAYERS");
				target.write(n + ".amount", src.readString(o + ".amount", null));
			} else if (type.equals("QUEST_POINTS")) {
				target.write(n + ".type", "LOGIC_QUEST_POINTS");
				target.write(n + ".category", src.readString(o + ".points_category", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{points}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("SCOREBOARD_TAG")) {
				target.write(n + ".type", "SCOREBOARD_TAG");
				target.write(n + ".tag_name", src.readString(o + ".objective_name", null));
				target.write(n + ".must_have", src.readString(o + ".operation", "HAS").equalsIgnoreCase("HAS"));
			} else if (type.equals("SCOREBOARD_VALUE")) {
				target.write(n + ".type", "LOGIC_SCOREBOARD_VALUE");
				target.write(n + ".tag_name", src.readString(o + ".objective_name", null));
				target.write(n + ".score_name", src.readString(o + ".score_name", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{points}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("QUEST_WENTTHROUGH_OBJECT")) {
				target.write(n + ".type", "QUEST_COMPLETED_OBJECT");
				target.write(n + ".model", src.readString(o + ".quest", null));
				target.write(n + ".branch", src.readString(o + ".branch", null));
				target.write(n + ".object", src.readString(o + ".object", null));
				if (src.contains(o + ".end_type")) {
					target.write(n + ".end_types", src.readStringList(o + ".end_type", null));
				}
				target.write(n + ".check_active", src.readString(o + ".check_active_quest", null));
			} else if (type.equals("TIME_OF_DAY")) {
				target.write(n + ".type", "TIME_IN_DAY");
				target.write(n + ".start.hour", src.readString(o + ".start_hour", "0"));
				target.write(n + ".start.minute", src.readString(o + ".start_minute", "0"));
				target.write(n + ".end.hour", src.readString(o + ".end_hour", "23"));
				target.write(n + ".end.minute", src.readString(o + ".end_minute", "59"));
			} else if (type.equals("VARIABLE")) {
				target.write(n + ".type", "LOGIC");
				String variable = src.readString(o + ".variable", null);
				target.write(n + ".logic",
						MigrationV6Config
								.operationToLogic(src.readBoolean(o + ".placeholder_api", false) ? (variable.contains("%") ? variable : "%" + variable + "%")
										: "{variable:" + variable + "}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("XP_LEVEL")) {
				target.write(n + ".type", "LOGIC_XP_LEVEL");
				target.write(n + ".logic", "{level} >= " + src.readString(o + ".level", "1"));
			} else if (type.equals("HEROES_CLASS_LEVEL")) {
				target.write(n + ".type", "HEROES_LOGIC");
				target.write(n + ".class", src.readString(o + ".class_name", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{class_level}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("HEROES_SKILL_LEVEL")) {
				target.write(n + ".type", "HEROES_LOGIC");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{skill_level}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("JOBSREBORN_JOB_LEVEL")) {
				target.write(n + ".type", "JOBSREBORN_LOGIC");
				target.write(n + ".job", src.readString(o + ".job_name", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{job_level}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("MCMMO_LEVEL")) {
				target.write(n + ".type", "MCMMO_LOGIC");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{skill_level}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("MCMMO_XP")) {
				target.write(n + ".type", "MCMMO_LOGIC");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{skill_xp}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("RACESOFTHANA_RACE")) {
				target.write(n + ".type", "RACESOFTHANA_RACE");
				target.write(n + ".race", src.readString(o + ".race_name", null));
			} else if (type.equals("SKILLAPI_CLASS")) {
				target.write(n + ".type", "SKILLAPI_LOGIC");
				target.write(n + ".logic", "{main_class_name} = " + src.readString(o + ".class_name", null));
			} else if (type.equals("SKILLAPI_LEVEL")) {
				target.write(n + ".type", "SKILLAPI_LOGIC");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{skill_level}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("SKILLAPI_LEVEL")) {
				target.write(n + ".type", "SKILLAPI_POINTS");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".logic",
						MigrationV6Config.operationToLogic("{skill_points}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			} else if (type.equals("MMOITEMS_ITEM")) {
				target.write(n + ".type", "ITEMS");
				target.write(n + ".items.count", src.readString(o + ".operation", "HAS").equalsIgnoreCase("HAS_NOT") ? 0 : src.readString(o + ".amount", "1"));
				migration.migrateMMOItem(src, o, target, n + ".items.a.item");
			} else {
				target.write(n + ".type", "TYPE_TO_FIX");
				MigrationV6Config.justCopyConfig(src, o, target, n + ".old_config");
				migration.error(">> Condition type " + type + " doesn't exist anymore, you'll need to fix it manually");
			}
		}

		migration.countMod();
	}

	static void migrateConditionsElement(MigrationV6Config migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		if (src.contains(o) && src.contains(o + ".conditions")) {
			target.write(n + ".match_amount", src.readString(o + ".required_valid", null));
			target.write(n + ".no_match_amount", src.readString(o + ".required_not_valid", null));
			if (src.isConfigurationSection(o + ".conditions")) {
				for (String key : src.readKeysForSection(o + ".conditions")) {
					migrateCondition(migration, src, o + ".conditions." + key, target, n + ".conditions." + key);
				}
			} else {
				for (String condition : src.readStringList(o + ".conditions", new ArrayList<>())) {
					target.write(n + ".conditions.global_" + condition, "global@" + condition);
				}
			}
			target.write(n + ".error_message", src.readStringList(o + ".general_error_message", null));

			migration.countMod();
		}
	}

}
