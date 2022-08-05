package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Models {

	private static final Map<String, String> FAIL_ACTION_MATCH = CollectionUtils.asMap(
			"PLAYER_BLOCK_PLACE", "fail_block_place",
			"PLAYER_BLOCK_BREAK", "fail_block_break",
			"PLAYER_CHAT", "fail_chat",
			"PLAYER_COMMAND", "fail_commands",
			"PLAYER_DISCONNECT", "fail_die",
			"PLAYER_DIE", "fail_disconnect",
			"PLAYER_ITEM_PICKUP", "fail_item_pickup",
			"PLAYER_ITEM_DROP", "fail_item_drop"
			);

	static void migrateModel(MigrationV6Config migration, YMLMigrationReading src, YMLMigrationWriting target) throws Throwable {
		// display
		target.write("display_name", src.readString("name", null));
		target.write("description", src.readStringList("description", null));
		MigrationV6Config.migrateNotify(target, "progress_notify", null, src.readString("actionbar", null), src.readString("bossbar", null), null, null, null);
		target.write("progress_notify_scoreboard", src.readString("scoreboard_enable", null));

		if (!String.valueOf(src.readString("dynmap_marker_location", null)).equalsIgnoreCase("null")) {
			target.write("dynmap_marker.location", src.readString("dynmap_marker_location", null));
			target.write("dynmap_marker.text", "Quest : " + src.readString("name", FileUtils.getSimpleName(src.getFile())));
		}

		// gui items
		for (QuestStatus status : QuestStatus.values()) {
			if (src.contains("gui.item_" + status.name().toLowerCase())) {
				MigrationV8Config.migrateItem(migration, src, "gui.item_" + status.name().toLowerCase(), target, "status_items." + status.name(), true);
			}
		}

		// instances/player/coop
		String saving = src.readString("saving", "");
		if (saving.equalsIgnoreCase("ENABLED")) {
			target.write("saving", "ENABLED");
		} else if (saving.equalsIgnoreCase("SERVER_EPHEMERIAL")) {
			target.write("saving", "PLUGIN_ACTIVE");
		} else if (saving.equalsIgnoreCase("PLAYER_EPHEMERIAL")) {
			target.write("saving", "PLAYER_ONLINE");
		}

		target.write("max_concurrent_instances", src.readString("max_concurrent_instances", null));
		target.write("max_concurrent_instances_queue", src.readString("max_concurrent_instances_queue", null));

		target.write("min_players", src.readString("min_players", null));
		target.write("max_players", src.readString("max_players", null));

		String allowCoopLeaveUntilRemainingCoop = src.readString("allow_coop_leave_until_remaining_coop", null);
		if (allowCoopLeaveUntilRemainingCoop != null) {
			Integer nb = NumberUtils.integerOrNull(allowCoopLeaveUntilRemainingCoop);
			target.write("min_active_players", nb != null ? nb + 1 : allowCoopLeaveUntilRemainingCoop + " + 1");
		}

		target.write("allow_leader_stop", src.readString("allow_stop", null));

		// restriction
		target.write("permission_start_restriction", src.readString("permission", null));

		if (src.contains("start_conditions")) {
			MigrationV6Conditions.migrateConditionsElement(migration, src, "start_conditions", target, "conditions_start_restriction");
		}

		if (src.contains("world_whitelist") || src.contains("world_blacklist")) {
			target.write("world_restriction.whitelist", src.readStringList("world_whitelist", null));
			target.write("world_restriction.blacklist", src.readStringList("world_blacklist", null));
		}

		if (src.contains("disabled_commands")) {
			target.write("command_restriction.blacklist", src.readString("disabled_commands", null));
		}

		// completion
		target.write("completion.max_completions", src.readString("max_completions", null));
		String completeOnlyForRole = src.readString("complete_only_for_role", null);
		if (completeOnlyForRole != null) {
			target.write("completion.apply_actor_restriction", "ROLE " + (completeOnlyForRole.equals("LEADER") ? "LEADER" : "COOP"));
		}

		// time limit
		String timeLimit = src.readString("time_limit", null);
		if (timeLimit != null) {
			Integer nb = NumberUtils.integerOrNull(timeLimit);
			if (nb == null || nb > 0) {
				target.write("time_limit.duration", MigrationV8Config.minutesToDuration(timeLimit));
				target.write("time_limit.fail_goto", src.readString("time_limit_fail_goto", null));
			}
		}

		// cooldown
		String cooldown = src.readString("cooldown", "DISABLED");
		if (!cooldown.equalsIgnoreCase("DISABLED")) {
			String[] split = cooldown.split(" ");
			if (split.length >= 2) {
				String type = split[0].toUpperCase();

				target.write("cooldown.duration", MigrationV8Config.minutesToDuration(split[1]));

				String cooldownOnlyForRole = src.readString("cooldown_only_for_role", null);
				if (cooldownOnlyForRole != null) {
					target.write("cooldown.apply_actor_restriction", "ROLE " + (cooldownOnlyForRole.equals("LEADER") ? "LEADER" : "COOP"));
				}

				List<String> endTypes = src.readBoolean("cooldown_if_leave", false) ? CollectionUtils.asList("COOP_LEAVE") : new ArrayList<>();
				if (type.equals("ENABLED")) {
					endTypes.addAll(CollectionUtils.asList("SUCCESS", "FAIL", "CANCEL"));
				} else if (type.equals("ENABLED_SUCCESS")) {
					endTypes.add("SUCCESS");
				} else if (type.equals("ENABLED_FAIL")) {
					endTypes.add("FAIL");
				} else if (type.equals("ENABLED_CANCEL")) {
					endTypes.add("CANCEL");
				} else if (type.equals("ENABLED_SUCCESS_AND_FAIL")) {
					endTypes.addAll(CollectionUtils.asList("SUCCESS", "FAIL"));
				} else if (type.equals("ENABLED_SUCCESS_AND_CANCEL")) {
					endTypes.addAll(CollectionUtils.asList("SUCCESS", "CANCEL"));
				} else if (type.equals("ENABLED_FAIL_AND_CANCEL")) {
					endTypes.addAll(CollectionUtils.asList("FAIL", "CANCEL"));
				}
				target.write("cooldown.end_types", endTypes);
			}
		}

		// fail actions
		for (String failAction : src.readStringList("fail_actions", new ArrayList<>())) {
			String match = FAIL_ACTION_MATCH.get(failAction.toUpperCase());
			if (match != null) {
				target.write("branches.global_" + match, "global@" + match);
			}
		}

		// branches
		for (String k : src.readKeysForSection("branches")) {
			migrateBranch(migration, src, "branches." + k, target, "branches." + k);
		}

		// end objects
		for (QuestEndType endType : QuestEndType.values()) {
			String p = endType.name().toLowerCase() + "_objects";
			if (src.contains(p)) {
				for (String k : src.readKeysForSection(p)) {
					MigrationV6Objects.migrateObject(migration, src, p + "." + k, target, "end_objects." + endType.name() + "." + k);
				}
			}
		}

		// done
		migration.countMod();
	}

	static void migrateBranch(MigrationV6Config migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		if (!src.readBoolean(o + ".show_in_detailed_progression", true)) {
			target.write(n + ".type", "SECRET");
		} else {
			target.write(n + ".display_name", src.readString(o + ".name", null));
		}

		target.write(n + ".starts_directly", src.readString(o + ".starts_directly", null));
		target.write(n + ".starts_at", src.readString(o + ".starts_at", null));

		for (String k : src.readKeysForSection(o + ".objects")) {
			MigrationV6Objects.migrateObject(migration, src, o + ".objects." + k, target, n + ".objects." + k);
		}
	}

}
