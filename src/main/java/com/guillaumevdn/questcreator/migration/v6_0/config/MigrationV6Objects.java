package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Objects {

	static void migrateObject(MigrationV6Config migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		String cancelEvent = src.readString(o + ".cancel_event", null);

		// display
		if (src.readBoolean(o + ".show_in_detailed_progression", true)) {
			target.write(n + ".name_long", src.readString(o + ".name", null));
			target.write(n + ".name_short", src.readString(o + ".progress_name", null));
			MigrationV6Config.migrateNotify(target, n + ".start_notify", src.readStringList(o + ".message", null), null, null, null, src, o + ".sound");
			MigrationV6Config.migrateNotify(target, n + ".complete_notify", src.readStringList(o + ".post_message", null), null, null, null, src, o + ".post_sound");
		}

		// pre-object
		target.write(n + ".start_delay", MigrationV8Config.secondsToDuration(src.readString(o + ".wait", null)));

		String timeLimit = src.readString(o + ".time_limit", null);
		if (timeLimit != null) {
			target.write(n + ".time_limit.duration", MigrationV8Config.minutesToDuration(timeLimit));
			target.write(n + ".time_limit.fail_goto", src.readString(o + ".time_limit_fail_goto", null));
			MigrationV6Config.migrateNotify(target, n + ".time_limit.reminder",
					src.readStringList(o + ".time_limit_reminder_chat", null),
					src.readString(o + ".time_limit_reminder_actionbar", null),
					src.readString(o + ".time_limit_reminder_bossbar", null),
					src.readString(o + ".time_limit_reminder_title", null),
					null,
					null
					);
		}

		target.write(n + ".execution_chance", src.readString(o + ".chance", null));

		// checkpoint
		if (src.contains(o + ".checkpoint")) {
			target.write(n + ".checkpoint.save_location", src.readString(o + ".checkpoint.save_location", null));
			target.write(n + ".checkpoint.save_specific_location", src.readString(o + ".checkpoint.save_specific_location", null));
			target.write(n + ".checkpoint.save_branches", src.readString(o + ".checkpoint.save_branches", null));
			target.write(n + ".checkpoint.save_individual_branches", src.readString(o + ".checkpoint.save_individual_branches", null));
			target.write(n + ".checkpoint.restore_on_respawn", migrateCheckpointRestoreType(src.readString(o + ".checkpoint.restore_on_respawn", null)));
			target.write(n + ".checkpoint.restore_on_connect", migrateCheckpointRestoreType(src.readString(o + ".checkpoint.restore_on_connect", null)));
			target.write(n + ".checkpoint.restore_on_resume", migrateCheckpointRestoreType(src.readString(o + ".checkpoint.restore_on_resume", null)));
			MigrationV6Conditions.migrateConditionsElement(migration, src, o + ".checkpoint.restore_conditons", target, n + ".checkpoint.restore_conditons");
			MigrationV6Conditions.migrateConditionsElement(migration, src, o + ".checkpoint.individual_restore_conditons", target, n + ".checkpoint.individual_restore_conditons");
			target.write(n + ".checkpoint.notify_restore", src.readString(o + ".checkpoint.message_and_sound_on_branch_restore", null));
		}

		// active object
		target.write(n + ".hide_chat", src.readString(o + ".hide_chat", null));

		String onlyForRole = src.readString(o + ".only_for_role", null);
		if (onlyForRole != null) {
			target.write(n + ".progress_actor_restriction", "ROLE " + (onlyForRole.equals("LEADER") ? "LEADER" : "COOP"));
		}

		target.write(n + ".progress_chance", src.readString(o + ".progress_chance", null));
		target.write(n + ".progress_chance_fail_cancel_event", src.readString(o + ".progress_chance_fail_cancel_event", null));

		if (src.contains(o + ".progress_conditions")) {
			MigrationV6Conditions.migrateConditionsElement(migration, src, o + ".progress_conditions", target, n + ".progress_conditions");
			target.write(n + ".progress_conditions_fail_cancel_event", cancelEvent);
		}

		target.write(n + ".progress_cancel_event", cancelEvent);

		// types
		String type = src.readString(o + ".type", null);
		if (type != null) {
			if (type.equals("CONDITIONS")) {
				// has fail goto : use a conditions switch
				String failGoto = src.readString(o + ".conditions.goto_if_not_valid", null);
				if (failGoto != null && !failGoto.equalsIgnoreCase("NONE")) {
					target.write(n + ".type", "CONDITIONS_SWITCH");
					MigrationV6Conditions.migrateConditionsElement(migration, src, o + ".conditions", target, n + ".cases.a.conditions");
					target.write(n + ".cases.a.goto", src.readString(o + ".goto", null));
					target.write(n + ".goto", failGoto);
				}
				// no fail goto : use progress conditions
				else {
					target.write(n + ".type", "NONE");
					MigrationV6Conditions.migrateConditionsElement(migration, src, o + ".conditions", target, n + ".progress_conditions");
				}
			}
			else if (type.equals("DIVERGE")) {
				target.write(n + ".type", "DIVERGE_CHAT");
				for (String k : src.readKeysForSection(o + ".choices")) {
					migrateDivergenceChat(migration, src, o + ".choices." + k, target, n + ".choices." + k);
				}
				target.write(n + ".repeat_delay", MigrationV8Config.secondsToDuration(src.readString(o + ".repeat_delay", null)));
			}
			else if (type.equals("DIVERGE_PHYSICAL")) {
				target.write(n + ".type", "DIVERGE_OBJECTS");
				for (String k : src.readKeysForSection(o + ".choices")) {
					migrateDivergenceObject(migration, src, o + ".choices." + k, target, n + ".choices." + k);
				}
			}
			else if (type.equals("GUILD")) {
				target.write(n + ".type", "GUILD");
				target.write(n + ".objects", src.readStringList(o + ".group_objects", null));
				target.write(n + ".ordered_objects", src.readString(o + ".execution_order", null));
				target.write(n + ".required_objects", src.readString(o + ".objects_required", null));
			}
			else if (type.equals("NO_ACTION")) {
				target.write(n + ".type", "NONE");
			}
			else if (type.equals("RANDOM")) {
				target.write(n + ".type", "RANDOM");
				target.write(n + ".gotos", src.readStringList(o + ".random", null));
				target.write(n + ".goto", src.readString(o + ".all_done_goto", null));
			}
			else if (type.equals("PLAYER_ACHIEVEMENT_AWARD")) {
				target.write(n + ".type", "PLAYER_ACHIEVEMENT_AWARD");
				target.write(n + ".achievement_type", src.readString(o + ".achievement_type", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_BED_ENTER")) {
				target.write(n + ".type", "PLAYER_BED_ENTER");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_BED_LEAVE")) {
				target.write(n + ".type", "PLAYER_BED_LEAVE");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_BLOCK_BREAK")) {
				target.write(n + ".type", "PLAYER_BLOCKS_BREAK");
				target.write(n + ".blocks.a.types", src.readString(o + ".block_type", null));
				target.write(n + ".blocks.a.states", src.readString(o + ".block_states", null));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
				target.write(n + ".allow_player_blocks", !src.readBoolean(o + ".ignore_player_blocks", false));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_BLOCK_FARM")) {
				target.write(n + ".type", "PLAYER_BLOCK_FARM");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_BLOCK_FIRE")) {
				target.write(n + ".type", "PLAYER_BLOCKS_IGNITE");
				target.write(n + ".blocks.a.types", src.readString(o + ".block_type", null));
				target.write(n + ".blocks.a.states", src.readString(o + ".block_states", null));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
				target.write(n + ".allow_player_blocks", false);
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_BLOCK_INTERACT")) {
				target.write(n + ".type", "PLAYER_BLOCKS_INTERACT");
				target.write(n + ".blocks.a.types", src.readString(o + ".block_type", null));
				target.write(n + ".blocks.a.states", src.readString(o + ".block_states", null));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
				target.write(n + ".allow_player_blocks", false);
				target.write(n + ".click_type", src.readString(o + ".click_type", null));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_BLOCK_PLACE")) {
				target.write(n + ".type", "PLAYER_BLOCKS_PLACE");
				target.write(n + ".blocks.a.types", src.readString(o + ".block_type", null));
				target.write(n + ".blocks.a.states", src.readString(o + ".block_states", null));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_BUCKET_FILL")) {
				target.write(n + ".type", "PLAYER_BUCKET_FILL");
				target.write(n + ".bucket_type", src.readString(o + ".bucket_type", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_BUTTON_CLICK")) {
				target.write(n + ".type", "PLAYER_BLOCKS_INTERACT");
				target.write(n + ".blocks.a.types", CollectionUtils.asList("ACACIA_BUTTON", "BIRCH_BUTTON", "DARK_OAK_BUTTON", "JUNGLE_BUTTON", "OAK_BUTTON", "SPRUCE_BUTTON", "STONE_BUTTON"));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
				target.write(n + ".click_type", "RIGHT_CLICK");
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_CHAT")) {
				target.write(n + ".type", "PLAYER_CHAT");
				target.write(n + ".whitelist", src.readStringList(o + ".chat_message", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_CHAT_VARIABLE")) {
				target.write(n + ".type", "PLAYER_CHAT");
				target.write(n + ".blacklist", src.readStringList(o + ".disallowed_words", null));
				target.write(n + ".min_length", src.readString(o + ".min_length", null));
				target.write(n + ".max_length", src.readString(o + ".max_length", null));
				target.write(n + ".store_in_variable", src.readString(o + ".variable", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_CONNECT")) {
				target.write(n + ".type", "PLAYER_CONNECT");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_CONTAINER_MANIPULATE")) {
				if (target.readString(o + ".manipulation_type", "MOVE_TO_TOP").equals("MOVE_TO_TOP")) {
					target.write(n + ".type", "CONTAINER_PUT");
				} else {
					target.write(n + ".type", "PLAYER_ITEMS_CONTAINER_TAKE");
				}
				MigrationV6Config.migrateItemObjective(migration, src, o + ".item", target, n + ".items.a", src.readString(o + ".amount", "1"));
				target.write(n + ".inventory_types", src.readStringList(o + ".inventory_type", null));
			}
			else if (type.equals("PLAYER_DAMAGE")) {
				target.write(n + ".type", "PLAYER_TAKE_DAMAGE");
				target.write(n + ".causes", src.readStringList(o + ".cause", null));
				target.write(n + ".goal", src.readString(o + ".damage", null));
			}
			else if (type.equals("PLAYER_DIE")) {
				target.write(n + ".type", "PLAYER_DIE");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_DISCONNECT")) {
				target.write(n + ".type", "PLAYER_DISCONNECT");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_ELYTRA_LAND")) {
				target.write(n + ".type", "PLAYER_ELYTRA_LAND");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_ENTITY_INTERACT")) {
				target.write(n + ".type", "PLAYER_ENTITIES_INTERACT");
				target.write(n + ".entities.a.names", src.readStringList(o + ".entity_name", null));
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_FALL_DISTANCE")) {
				target.write(n + ".type", "PLAYER_ELYTRA_LAND");
				target.write(n + ".goal", src.readString(o + ".distance", null));
			}
			else if (type.equals("PLAYER_FISH")) {
				if (target.readString(o + ".caught_tolerance", "FISH").contains("FISH")) {
					target.write(n + ".type", "PLAYER_ITEMS_FISH");
					MigrationV6Config.migrateItemObjective(migration, src, o + ".item", target, n + ".items.a", src.readString(o + ".amount", "1"));
				} else {
					target.write(n + ".type", "PLAYER_ENTITIES_CATCH");
					MigrationV6Config.migrateEntity(src, o + ".mob", target, n + ".entities.a");
					target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
				}
			}
			else if (type.equals("PLAYER_FROST_WALKER")) {
				target.write(n + ".type", "PLAYER_BLOCK_FROST_WALK");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_HEALTH_GAIN")) {
				target.write(n + ".type", "PLAYER_GAIN_HEALTH");
				target.write(n + ".final_health", true);
				target.write(n + ".goal", src.readString(o + ".end_health", null));
			}
			else if (type.equals("PLAYER_ITEM_CONSUME")) {
				target.write(n + ".type", "PLAYER_ITEMS_CONSUME");
				MigrationV6Config.migrateItemObjective(migration, src, o + ".item", target, n + ".items.a", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_ITEM_CRAFT")) {
				target.write(n + ".type", "PLAYER_ITEMS_CRAFT");
				MigrationV6Config.migrateItemObjective(migration, src, o + ".item", target, n + ".items.a", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_ITEM_DROP")) {
				target.write(n + ".type", "PLAYER_ITEMS_DROP");
				MigrationV6Config.migrateItemObjective(migration, src, o + ".item", target, n + ".items.a", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_ITEM_ENCHANT")) {
				target.write(n + ".type", "PLAYER_ITEMS_ENCHANT");
				MigrationV6Config.migrateItemObjective(migration, src, o + ".item", target, n + ".items.a", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_ITEM_FURNACE_EXTRACT")) {
				target.write(n + ".type", "PLAYER_ITEMS_CONTAINER_TAKE");
				target.write(n + ".inventory_types", CollectionUtils.asList("FURNACE"));
				MigrationV6Config.migrateItemObjective(migration, src, o + ".item", target, n + ".items.a", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_ITEM_HAS")) {
				target.write(n + ".type", "NONE");
				MigrationV6Config.migrateItemMatch(migration, src, o + ".item", target, n + ".items_needed.items.a", src.readString(o + ".amount", "1"));
				if (Boolean.parseBoolean(src.readString(o + ".item.remove_after_action", null))) {
					target.write(n + ".items_needed.take", "true");
				}
			}
			else if (type.equals("PLAYER_ITEM_PICKUP")) {
				target.write(n + ".type", "PLAYER_ITEMS_PICKUP");
				MigrationV6Config.migrateItemObjective(migration, src, o + ".item", target, n + ".items.a", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_JUMP")) {
				target.write(n + ".type", "PLAYER_JUMP");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_JUMP_HORSE")) {
				target.write(n + ".type", "PLAYER_HORSE_JUMP");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_LEVER_CLICK")) {
				target.write(n + ".type", "PLAYER_BLOCKS_INTERACT");
				target.write(n + ".blocks.a.types", CollectionUtils.asList("LEVER"));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
				target.write(n + ".click_type", "RIGHT_CLICK");
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_LOG_STRIP")) {
				target.write(n + ".type", "PLAYER_BLOCKS_STRIP");
				target.write(n + ".blocks.a.types", src.readString(o + ".block_type", null));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_MOB_DISMOUNT")) {
				target.write(n + ".type", "PLAYER_ENTITIES_DISMOUNT");
				MigrationV6Config.migrateMixEntities(src, o + ".mobs", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_MOB_KILL")) {
				target.write(n + ".type", "PLAYER_ENTITIES_KILL");
				MigrationV6Config.migrateMixEntities(src, o + ".mobs", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_MOB_MOUNT")) {
				target.write(n + ".type", "PLAYER_ENTITIES_MOUNT");
				MigrationV6Config.migrateMixEntities(src, o + ".mobs", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_MOB_SHEAR")) {
				target.write(n + ".type", "PLAYER_ENTITIES_SHEAR");
				MigrationV6Config.migrateMixEntities(src, o + ".mobs", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_MOB_KILL")) {
				target.write(n + ".type", "PLAYER_ENTITIES_SPAWN");
				MigrationV6Config.migrateMixEntities(src, o + ".mobs", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_MOB_TAME")) {
				target.write(n + ".type", "PLAYER_ENTITIES_TAME");
				MigrationV6Config.migrateMixEntities(src, o + ".mobs", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_PLAYER_KILL")) {
				target.write(n + ".type", "PLAYER_ENTITIES_KILL");
				target.write(n + ".entities.a.types", CollectionUtils.asList("PLAYER"));
				target.write(n + ".entities.a.names", src.readStringList(o + ".player_name", null));
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_PORTAL_ENTER")) {
				target.write(n + ".type", "PLAYER_PORTAL_ENTER");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_PORTAL_EXIT")) {
				target.write(n + ".type", "PLAYER_PORTAL_LEAVE");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_POTION_THROW")) {
				target.write(n + ".type", "PLAYER_ITEMS_THROW");
				target.write(n + ".items.a.item.type", "SPLASH_POTION");
				target.write(n + ".items.a.item.custom_effects.a.type", src.readString(o + ".effect", null));
				target.write(n + ".items.a.item.check", "SameBase");
				target.write(n + ".items.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_PRESSURE_PLATE_ENABLE")) {
				target.write(n + ".type", "PLAYER_BLOCKS_INTERACT");
				target.write(n + ".blocks.a.types", src.readStringList(o + ".block_type", null));
				target.write(n + ".blocks.a.states", src.readStringList(o + ".block_states", null));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_PROJECTILE_SHOOT")) {
				target.write(n + ".type", "PLAYER_SHOOT_PROJECTILE");
				target.write(n + ".projectile_type", src.readString(o + ".projectile_type", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_RESPAWN")) {
				target.write(n + ".type", "PLAYER_RESPAWN");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_SNEAK")) {
				target.write(n + ".type", "PLAYER_SNEAK");
				target.write(n + ".goal", MigrationV8Config.secondsToDuration(src.readString(o + ".time", null)));
			}
			else if (type.equals("PLAYER_SNEAK_TOGGLE")) {
				target.write(n + ".type", "PLAYER_TOGGLE_SNEAK");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_WALK_DISTANCE")) {
				target.write(n + ".type", "PLAYER_WALK_DISTANCE");
				target.write(n + ".goal", src.readString(o + ".distance", null));
			}
			else if (type.equals("PLAYER_TREE_GROW")) {
				target.write(n + ".type", "PLAYER_TREE_GROW");
				target.write(n + ".tree_type", src.readString(o + ".tree_type", null));
				target.write(n + ".goal", src.readString(o + ".distance", null));
			}
			else if (type.equals("PLAYER_VARIABLE_VALUE")) {
				target.write(n + ".type", "NONE");
				target.write(n + ".progress_conditions.conditions.a.type", "LOGIC");
				String variable = src.readString(o + ".variable", null);
				target.write(n + ".progress_conditions.conditions.a.logic", MigrationV6Config.operationToLogic(src.readBoolean(o + ".placeholder_api", false) ? (variable.contains("%") ? variable : "%" + variable + "%") : "{variable:" + variable + "}", src.readString(o + ".operation", null), src.readString(o + ".value", null)));
			}
			else if (type.equals("PLAYER_VEHICLE_DISTANCE")) {
				target.write(n + ".type", "PLAYER_VEHICLE_DISTANCE");
				target.write(n + ".vehicle_type", src.readString(o + ".vehicle_type", null));
				target.write(n + ".goal", src.readString(o + ".distance", null));
			}
			else if (type.equals("PLAYER_VEHICLE_ENTER")) {
				target.write(n + ".type", "PLAYER_VEHICLE_ENTER");
				target.write(n + ".vehicle_type", src.readString(o + ".vehicle_type", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_VEHICLE_EXIT")) {
				target.write(n + ".type", "PLAYER_VEHICLE_LEAVE");
				target.write(n + ".vehicle_type", src.readString(o + ".vehicle_type", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_VILLAGER_TRADE")) {
				target.write(n + ".type", "PLAYER_ITEMS_TRADE");
				for (String k : src.readKeysForSection(o + ".received_items")) {
					MigrationV6Config.migrateItemObjective(migration, src, o + "received_items." + k, target, n + ".items." + k, src.readString(o + ".amount", "1"));
				}
			}
			else if (type.equals("PLAYER_WAIT")) {
				target.write(n + ".type", "PLAYER_WAIT");
				target.write(n + ".goal", MigrationV8Config.secondsToDuration(src.readString(o + ".time", null)));
			}
			else if (type.equals("PLAYER_WALK")) {
				target.write(n + ".type", "PLAYER_POSITION");
				if (src.readString(o + ".walk_type", "WALK_TO").equalsIgnoreCase("WALK_AWAY_FROM")) {
					MigrationV6Config.migratePositionReverse(src, o + ".location", target, n + ".position");
				}
			}
			else if (type.equals("PLAYER_XP_BOTTLE_THROW")) {
				target.write(n + ".type", "PLAYER_ITEMS_THROW");
				target.write(n + ".items.a.item.type", CollectionUtils.asList("EXPERIENCE_BOTTLE"));
				target.write(n + ".items.a.item.check", "SameBase");
				target.write(n + ".items.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_XP_GAIN")) {
				target.write(n + ".type", "PLAYER_GAIN_XP");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_ACHIEVEMENT_GIVE")) {
				target.write(n + ".type", "SERVER_ACHIEVEMENT_AWARD");
				target.write(n + ".achievement_type", src.readString(o + ".achievement_type", null));
			}
			else if (type.equals("SERVER_ACTION_LIST")) {
				target.write(n + ".type", "SERVER_ACTIONS");
				List<String> actions = new ArrayList<>();
				for (String action : src.readStringList(o + ".actions", new ArrayList<>())) {
					String[] split = action.split(" ");
					String actionType = split[0].toUpperCase();
					if (actionType.equals("WAIT")) {
						if (split.length >= 2) {
							Integer nb = NumberUtils.integerOrNull(split[1]);
							if (nb != null) {
								actions.add("WAIT_TICKS " + nb * 20);
							} else {
								actions.add("WAIT_TICKS " + split[1]);
							}
						}
					}
					else if (actionType.equals("MESSAGE")) {
						actions.add("SEND_MESSAGE " + (split.length >= 2 ? action.substring(action.indexOf(' ') + 1) : "&r"));
					}
					else if (actionType.equals("COMMAND")) {
						if (split.length >= 3) {
							boolean asPlayer = split[1].equalsIgnoreCase("AS_PLAYER");
							actions.add("PERFORM_COMMAND " + (asPlayer ? "AS_PLAYER " : "") + action.substring(action.indexOf(' ', "COMMAND AS_".length())));
						}
					}
					else if (actionType.equals("TITLE")) {
						if (split.length >= 2) {
							actions.add("SEND_TITLE " + action.substring(action.indexOf(' ') + 1));
						}
					}
					else if (actionType.equals("SOUND")) {
						if (split.length >= 2) {
							actions.add("SEND_SOUND " + action.substring(action.indexOf(' ') + 1));
						}
					}
					else if (actionType.equals("PARTICLES")) {
						if (split.length >= 2) {
							actions.add("SEND_PARTICLES " + split[1] + " " + split[2] + " " + split[3]);
							target.write(n + ".position.type", "SINGLE");
							target.write(n + ".position.location", split[4]);
						}
					}
					else if (actionType.equals("EFFECT")) {
						if (split.length >= 2) {
							Integer level = NumberUtils.integerOrNull(split[2]);
							if (level != null) {
								actions.add("GIVE_EFFECT " + split[1] + " " + (level == 0 ? 0 : level - 1) + " " + split[3]);
							}
						}
					}
					else if (actionType.equals("OBJECT")) {
						if (split.length >= 2) {
							actions.add("PERFORM_OBJECT " + action.substring(action.indexOf(' ') + 1));
						}
					}
					else if (actionType.equals("STARTBRANCH")) {
						if (split.length >= 2) {
							actions.add("START_BRANCH " + action.substring(action.indexOf(' ') + 1));
						}
					}
					else if (actionType.equals("STOPBRANCH")) {
						if (split.length >= 2) {
							actions.add("STOP_BRANCH " + action.substring(action.indexOf(' ') + 1));
						}
					}
				}
				if (!actions.isEmpty()) {
					target.write(n + ".actions", actions);
				}
			}
			else if (type.equals("SERVER_BLOCK_PLACE")) {
				target.write(n + ".type", "SERVER_BLOCKS_PLACE");
				target.write(n + ".block_type", src.readString(o + ".block_type", null));
				target.write(n + ".block_states", src.readStringList(o + ".block_states", null));
			}
			else if (type.equals("SERVER_CAMERA_MODE_TOGGLE")) {
				target.write(n + ".type", "SERVER_CAMERA_MODE_TOGGLE");
				target.write(n + ".toggle", src.readString(o + ".toggle", null));
			}
			else if (type.equals("SERVER_COMMANDS_PERFORM")) {
				target.write(n + ".type", "SERVER_COMMANDS_PERFORM");
				target.write(n + ".commands", src.readStringList(o + ".commands", null));
				target.write(n + ".as_player", src.readString(o + ".execution_type", "AS_SERVER").equalsIgnoreCase("AS_PLAYER"));
			}
			else if (type.equals("SERVER_EXPLOSION_CREATE")) {
				target.write(n + ".type", "SERVER_EXPLOSIONS_CREATE");
				target.write(n + ".power", src.readString(o + ".power", null));
			}
			else if (type.equals("SERVER_FIREWORK_SPAWN")) {
				target.write(n + ".type", "SERVER_FIREWORKS_LAUNCH");
				target.write(n + ".effects.a.type", src.readString(o + ".firework.type", "CREEPER"));
				target.write(n + ".effects.a.colors", src.readStringList(o + ".firework.color", CollectionUtils.asList("AQUA")));
				target.write(n + ".effects.a.fade_colors", src.readStringList(o + ".firework.fade_color", CollectionUtils.asList("BLUE")));
				target.write(n + ".effects.a.flicker", src.readString(o + ".firework.flicker", "true"));
				target.write(n + ".effects.a.trail", src.readString(o + ".firework.trail", "true"));
				target.write(n + ".count", src.readString(o + ".count", null));
			}
			else if (type.equals("SERVER_ITEMS_DROP")) {
				target.write(n + ".type", "SERVER_ITEMS_DROP");
				for (String k : src.readKeysForSection(o + ".items")) {
					MigrationV8Config.migrateItem(migration, src, o + ".items." + k, target, n + ".items." + k, true);
				}
				target.write(n + ".count", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_ITEMS_GIVE")) {
				target.write(n + ".type", "SERVER_ITEMS_GIVE");
				for (String k : src.readKeysForSection(o + ".items")) {
					MigrationV8Config.migrateItem(migration, src, o + ".items." + k, target, n + ".items." + k, true);
				}
				target.write(n + ".count", src.readString(o + ".amount", null));
				target.write(n + ".link_to_quest", src.readString(o + ".prevent_abandonment", null));
			}
			else if (type.equals("SERVER_ITEMS_REMOVE")) {
				target.write(n + ".type", "SERVER_ITEMS_TAKE");
				for (String k : src.readKeysForSection(o + ".items")) {
					MigrationV6Config.migrateItemMatch(migration, src, o + ".items." + k, target, n + ".items." + k, src.readString(o + ".amount", "1"));
				}
				target.write(n + ".count", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_JOURNAL_ENTRY_ADD")) {
				target.write(n + ".type", "NONE");
				target.write(n + ".complete_journal_entry.entry_title", src.readString(o + ".entry_title", null));
				target.write(n + ".complete_journal_entry.entry_detail", src.readString(o + ".entry_detail", null));
			}
			else if (type.equals("SERVER_LIGHTNING_STRIKE")) {
				target.write(n + ".type", "SERVER_LIGHTNING_STRIKE");
				target.write(n + ".damage", src.readString(o + ".damage", null));
				target.write(n + ".count", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_MOB_KILL")) {
				target.write(n + ".type", "SERVER_ENTITIES_KILL");
				MigrationV6Config.migrateEntity(src, o + ".mob", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("SERVER_MOB_SPAWN")) {
				target.write(n + ".type", "SERVER_ENTITIES_SPAWN");
				MigrationV6Config.migrateEntity(src, o + ".mob", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
				target.write(n + ".link_to_quest", src.readString(o + ".quest_limited_mob", null));
			}
			else if (type.equals("SERVER_MOB_TELEPORT")) {
				target.write(n + ".type", "SERVER_ENTITIES_TELEPORT");
				MigrationV6Config.migrateEntity(src, o + ".mob", target, n + ".entities.a");
				target.write(n + ".entities.a.goal", src.readString(o + ".amount", "1"));
				target.write(n + ".teleport_position.type", "SINGLE");
				target.write(n + ".teleport_position.location", src.readString(o + ".teleport_to", null));
			}
			else if (type.equals("SERVER_MONEY_CHANGE")) {
				target.write(n + ".type", "SERVER_LOGIC_MONEY");
				target.write(n + ".currency", "VAULT");
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("SERVER_QUEST_POINTS_CHANGE")) {
				target.write(n + ".type", "SERVER_LOGIC_POINTS");
				target.write(n + ".category", src.readString(o + ".points_category", null));
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("SERVER_PARTICLES_DISPLAY")) {
				target.write(n + ".type", "SERVER_ACTIONS");
				target.write(n + ".actions", CollectionUtils.asList("SEND_PARTICLES " + src.readString(o + ".particle_type", "HEART") + " " + src.readString(o + ".amount", "1") + " " + src.readString(o + ".quest_players_only", "true")));
			}
			else if (type.equals("SERVER_PLAYER_CLEAR")) {
				target.write(n + ".type", "SERVER_ITEMS_CLEAR");
			}
			else if (type.equals("SERVER_PLAYER_DAMAGE")) {
				target.write(n + ".type", "SERVER_PLAYER_DAMAGE");
				target.write(n + ".damage", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_PLAYER_EFFECTS_GIVE")) {
				target.write(n + ".type", "SERVER_PLAYER_EFFECTS_GIVE");
				List<String> effectsKeys = src.readKeysForSection(o + ".effects");
				for (String k : effectsKeys) {
					target.write(n + ".effects." + k + ".type", src.readString(o + ".effects." + k + ".type", null));
					target.write(n + ".effects." + k + ".amplifier", src.readString(o + ".effects." + k + ".amplifier", null));
					target.write(n + ".effects." + k + ".duration", MigrationV8Config.ticksToDuration(src.readString(o + ".effects." + k + ".duration", null)));
				}
				target.write(n + ".count", effectsKeys.size());
			}
			else if (type.equals("SERVER_PLAYER_EFFECTS_REMOVE")) {
				target.write(n + ".type", "SERVER_PLAYER_EFFECTS_REMOVE");
				List<String> types = new ArrayList<>();
				for (String k : src.readKeysForSection(o + ".effects")) {
					String t = src.readString(o + ".effects." + k + ".type", null);
					if (t != null) {
						types.add(t);
					}
				}
				target.write(n + ".effects", types);
				target.write(n + ".count", types.size());
			}
			else if (type.equals("SERVER_PLAYER_TELEPORT")) {
				target.write(n + ".type", "SERVER_PLAYER_TELEPORT");
			}
			else if (type.equals("SERVER_PLAYER_TELEPORT")) {
				target.write(n + ".type", "SERVER_LOGIC_POINTS");
				target.write(n + ".category", src.readString(o + ".points_category", null));
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("SERVER_TITLE_SEND")) {
				target.write(n + ".type", "SERVER_ACTIONS");
				String title = src.readString(o + ".title.title", "");
				String subtitle = src.readString(o + ".title.subtitle", "");
				String fadeIn = src.readString(o + ".title.fade_in", "10");
				String duration = src.readString(o + ".title.duration", "80");
				String fadeOut = src.readString(o + ".title.fade_out", "10");
				target.write(n + ".actions", CollectionUtils.asList("SEND_TITLE " + fadeIn + " " + duration + " " + fadeOut + " " + title + "," + subtitle));
			}
			else if (type.equals("SERVER_ACTIONBAR_SEND")) {
				target.write(n + ".type", "SERVER_ACTIONS");
				target.write(n + ".actions", CollectionUtils.asList("SEND_ACTIONBAR " + src.readString(o + ".actionbar", "")));
			}
			else if (type.equals("SERVER_VARIABLE_CHANGE")) {
				target.write(n + ".type", "SERVER_LOGIC_VARIABLE");
				target.write(n + ".variable", src.readString(o + ".variable", null));
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("SERVER_XP_CHANGE")) {
				target.write(n + ".type", "SERVER_LOGIC_XP");
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("PLAYER_ADVANCEDMOBARENA_ARENA_FINISH")) {
				target.write(n + ".type", "PLAYER_ADVANCEDMOBARENA_ARENA_COMPLETE");
				target.write(n + ".arena", src.readString(o + ".arena_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_ADVANCEDMOBARENA_ARENA_START")) {
				target.write(n + ".type", "PLAYER_ADVANCEDMOBARENA_ARENA_START");
				target.write(n + ".arena", src.readString(o + ".arena_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE")) {
				target.write(n + ".type", "PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE");
				target.write(n + ".arena", src.readString(o + ".arena_id", null));
				target.write(n + ".wave_number", src.readString(o + ".wave_number", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_ADVANCEDMOBARENA_WAVE_START")) {
				target.write(n + ".type", "PLAYER_ADVANCEDMOBARENA_WAVE_START");
				target.write(n + ".arena", src.readString(o + ".arena_id", null));
				target.write(n + ".wave_number", src.readString(o + ".wave_number", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_CITIZENS_NPC_INTERACT")) {
				target.write(n + ".type", "PLAYER_CITIZENS_NPC_INTERACT");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_CITIZENS_NPC_KILL")) {
				target.write(n + ".type", "PLAYER_CITIZENS_NPC_KILL");
				target.write(n + ".npc", src.readString(o + ".npc", null));
			}
			else if (type.equals("SERVER_CITIZENS_NPC_MOVE")) {
				if (src.readString(o + ".operation", "WALK_TO").equalsIgnoreCase("TELEPORT")) {
					target.write(n + ".type", "SERVER_CITIZENS_NPC_TELEPORT");
					target.write(n + ".npc", src.readString(o + ".npc", null));
				} else {
					target.write(n + ".type", "SERVER_CITIZENS_NPC_NAVIGATE");
					target.write(n + ".npc", src.readString(o + ".npc", null));
					target.write(n + ".wait_for_completion", src.readString(o + ".operation", "WALK_TO").equalsIgnoreCase("WALK_TO_WAIT_COMPLETION"));
				}
			}
			else if (type.equals("SERVER_CITIZENS_NPC_DISPLAY_CHANGE")) {
				String operation = src.readString(o + ".operation", "");
				if (operation.equalsIgnoreCase("HIDE")) {
					target.write(n + ".type", "SERVER_CITIZENS_NPC_HIDE");
					target.write(n + ".npc", src.readString(o + ".npc", null));
				} else if (operation.equalsIgnoreCase("SHOW")) {
					target.write(n + ".type", "SERVER_CITIZENS_NPC_SHOW");
					target.write(n + ".npc", src.readString(o + ".npc", null));
				}
			}
			else if (type.equals("PLAYER_DREAMFISH_FISH")) {
				target.write(n + ".type", "PLAYER_DREAMFISH_FISH");
				target.write(n + ".fishes.a.fishes", src.readString(o + ".fish", null));
				target.write(n + ".fishes.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("PLAYER_DUNGEONSXL_DUNGEON_FINISH")) {
				target.write(n + ".type", "PLAYER_DUNGEONSXL_DUNGEON_START");
				target.write(n + ".dungeon", src.readString(o + ".dungeon_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_DUNGEONSXL_DUNGEON_START")) {
				target.write(n + ".type", "PLAYER_DUNGEONSXL_DUNGEON_START");
				target.write(n + ".dungeon", src.readString(o + ".dungeon_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_DUNGEONSXL_FLOOR_START")) {
				target.write(n + ".type", "PLAYER_DUNGEONSXL_FLOOR_START");
				target.write(n + ".dungeon", src.readString(o + ".dungeon_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_DUNGEONSXL_FLOOR_FINISH")) {
				target.write(n + ".type", "PLAYER_DUNGEONSXL_FLOOR_COMPLETE");
				target.write(n + ".dungeon", src.readString(o + ".dungeon_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_HEROES_XP_CHANGE")) {
				target.write(n + ".type", "SERVER_HEROES_LOGIC_XP");
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("SERVER_HEROES_XP_CHANGE")) {
				target.write(n + ".type", "SERVER_HEROES_LOGIC_XP");
				target.write(n + ".job", src.readString(o + ".job_name", null));
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("PLAYER_MAGIC_MOB_KILL")) {
				target.write(n + ".type", "PLAYER_MAGIC_MOB_KILL");
				target.write(n + ".mob", src.readString(o + ".mob_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MAGIC_SPELL_ADD")) {
				target.write(n + ".type", "PLAYER_MAGIC_SPELL_ADD");
				target.write(n + ".spell", src.readString(o + ".spell_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MAGIC_SPELL_CAST")) {
				target.write(n + ".type", "PLAYER_MAGIC_SPELL_CAST");
				target.write(n + ".spell", src.readString(o + ".spell_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MAGIC_SPELL_UPRADE")) {
				target.write(n + ".type", "PLAYER_MAGIC_SPELL_UPRADE");
				target.write(n + ".spell", src.readString(o + ".spell_id", null));
				target.write(n + ".wand", src.readString(o + ".wand_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MAGIC_WAND_ACTIVATE")) {
				target.write(n + ".type", "PLAYER_MAGIC_WAND_ACTIVATE");
				target.write(n + ".wand", src.readString(o + ".wand_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MAGIC_WAND_CRAFT")) {
				target.write(n + ".type", "PLAYER_MAGIC_WAND_CRAFT");
				target.write(n + ".wand", src.readString(o + ".wand_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MAGIC_WAND_DEACTIVATE")) {
				target.write(n + ".type", "PLAYER_MAGIC_WAND_DEACTIVATE");
				target.write(n + ".wand", src.readString(o + ".wand_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MAGIC_WAND_UPGRADE")) {
				target.write(n + ".type", "PLAYER_MAGIC_WAND_UPGRADE");
				target.write(n + ".wand", src.readString(o + ".wand_id", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MCMMO_LEVEL_GAIN")) {
				target.write(n + ".type", "PLAYER_MCMMO_LEVEL_GAIN");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_MCMMO_XP_GAIN")) {
				target.write(n + ".type", "PLAYER_MCMMO_XP_GAIN");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_MCMMO_LEVEL_CHANGE")) {
				target.write(n + ".type", "SERVER_MCMMO_LOGIC_LEVEL");
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("SERVER_MCMMO_XP_CHANGE")) {
				target.write(n + ".type", "SERVER_MCMMO_LOGIC_XP");
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("PLAYER_MMOITEMS_BLOCK_BREAK")) {
				target.write(n + ".type", "PLAYER_BLOCKS_BREAK");
				target.write(n + ".blocks.a.types", src.readString(o + ".block_type", null));
				target.write(n + ".blocks.a.states", src.readString(o + ".block_states", null));
				target.write(n + ".blocks.a.goal", src.readString(o + ".amount", "1"));
				target.write(n + ".allow_player_blocks", !src.readBoolean(o + ".ignore_player_blocks", false));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_MYTHICMOBS_KILL")) {
				target.write(n + ".type", "PLAYER_MYTHICMOBS_MOBS_KILL");
				migrateMythicMobTypeOrFaction(src, o, target, n + ".mobs.a");
				target.write(n + ".mobs.a.goal", src.readString(o + ".amount", "1"));
			}
			else if (type.equals("SERVER_MYTHICMOBS_MOBS_SIGNAL")) {
				target.write(n + ".type", "SERVER_MYTHICMOBS_MOBS_SIGNAL");
				migrateMythicMobTypeOrFaction(src, o, target, n + ".mobs.a");
				target.write(n + ".signal", src.readString(o + ".signal", null));
			}
			else if (type.equals("SERVER_MYTHICMOBS_SPAWN")) {
				target.write(n + ".type", "SERVER_MYTHICMOBS_MOBS_SPAWN");
				migrateMythicMobTypeOrFaction(src, o, target, n + ".mobs.a");
				target.write(n + ".link_to_quest", src.readString(o + ".quest_limited_mob", null));
			}
			else if (type.equals("PLAYER_NUVOTIFIER_VOTE")) {
				target.write(n + ".type", "PLAYER_NUVOTIFIER_VOTE");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_PHATLOOTS_LOOT")) {
				target.write(n + ".type", "PLAYER_PHATLOOTS_LOOT");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_PHATLOOTS_LOOT")) {
				target.write(n + ".type", "SERVER_PHATLOOTS_LOOT");
			}
			else if (type.equals("PLAYER_SKILLAPI_CAST")) {
				target.write(n + ".type", "PLAYER_SKILLAPI_SKILL_CAST");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_SKILLAPI_UPGRADE")) {
				target.write(n + ".type", "PLAYER_SKILLAPI_SKILL_UGRADE");
				target.write(n + ".skill", src.readString(o + ".skill_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_SKILLAPI_CLASS_GAIN_XP")) {
				target.write(n + ".type", "PLAYER_SKILLAPI_SKILL_UGRADE");
				target.write(n + ".class", src.readString(o + ".class_name", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("SERVER_SKILLAPI_LEVEL_CHANGE")) {
				target.write(n + ".type", "SERVER_SKILLAPI_LOGIC_CLASS_LEVEL");
				target.write(n + ".class", src.readString(o + ".class_name", null));
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("SERVER_SKILLAPI_POINTS_CHANGE")) {
				target.write(n + ".type", "SERVER_SKILLAPI_LOGIC_CLASS_POINTS");
				target.write(n + ".class", src.readString(o + ".class_name", null));
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("SERVER_SKILLAPI_XP_CHANGE")) {
				target.write(n + ".type", "SERVER_SKILLAPI_LOGIC_CLASS_XP");
				target.write(n + ".class", src.readString(o + ".class_name", null));
				migrateServerLogic(src, o, target, n);
			}
			else if (type.equals("PLAYER_VOTINGPLUGIN_VOTE")) {
				target.write(n + ".type", "PLAYER_VOTINGPLUGIN_VOTE");
				target.write(n + ".goal", src.readString(o + ".amount", null));
			}
			else if (type.equals("PLAYER_NPC_ATTACK")) {
				target.write(n + ".type", "PLAYER_GCORE_NPC_INTERACT");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("PLAYER_NPC_INTERACT")) {
				target.write(n + ".type", "PLAYER_GCORE_NPC_INTERACT");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
				migrateItemsNeeded(migration, src, o, target, n);
			}
			else if (type.equals("SERVER_NPC_MOVE")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_NAVIGATE");
				target.write(n + ".npc", src.readString(o + ".npc", null));
			}
			else if (type.equals("SERVER_NPC_MOVE_WAIT")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_NAVIGATE");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".wait_for_completion", "true");
			}
			else if (type.equals("SERVER_NPC_TELEPORT")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_TELEPORT");
				target.write(n + ".npc", src.readString(o + ".npc", null));
			}
			else if (type.equals("SERVER_NPC_SHOW")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_SHOW");
				target.write(n + ".npc", src.readString(o + ".npc", null));
			}
			else if (type.equals("SERVER_NPC_HIDE")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_HIDE");
				target.write(n + ".npc", src.readString(o + ".npc", null));
			}
			else if (type.equals("SERVER_NPC_SET_EQUIPMENT")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_SET_EQUIPMENT");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				for (String itemPath : CollectionUtils.asList("held_item", "held_item_off", "boots", "leggings", "chestplate", "helmet")) {
					MigrationV8Config.migrateItem(migration, src, o + "." + itemPath, target, n + "." + itemPath, true);
				}
			}
			else if (type.equals("SERVER_NPC_SET_NAME")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_SET_NAME");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".npc_name", src.readString(o + ".npc_name", null));
			}
			else if (type.equals("SERVER_NPC_SET_SKIN")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_SET_SKIN");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".skin_data", src.readString(o + ".skin_data", null));
				target.write(n + ".skin_signature", src.readString(o + ".skin_signature", null));
			}
			else if (type.equals("SERVER_NPC_SET_STATUS")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_SET_STATUS");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".status", src.readStringList(o + ".status", new ArrayList<>()));
			}
			else if (type.equals("SERVER_NPC_SET_TARGET_DISTANCE")) {
				target.write(n + ".type", "SERVER_GCORE_NPC_SET_TARGET_DISTANCE");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".target_distance", src.readString(o + ".target_distance", null));
			}
			else if (type.equals("PLAYER_MMOITEMS_CITIZENS_NPC_INTERACT") || type.equals("PLAYER_MMOITEMS_NPC_INTERACT")) {
				target.write(n + ".type", "PLAYER_" + (type.contains("CITIZENS") ? "CITIZENS" : "GCORE") +"_NPC_INTERACT");
				target.write(n + ".npc", src.readString(o + ".npc", null));
				target.write(n + ".goal", src.readString(o + ".amount", null));
				migration.migrateMMOItem(src, o, target, n + ".items_needed.a.item");
				target.write(n + ".items_needed.a.goal", src.readString(o + ".item_amount", "1"));
				if (src.readBoolean(o + ".must_have_in_hand", false)) {
					target.write(n + ".items_needed.a.in_hand", true);
				}
				if (src.readBoolean(o + ".remove_after_action", false)) {
					target.write(n + ".items_needed.a.take", true);
				}
			}
			else if (type.equals("SERVER_MMOITEMS_ITEM_GIVE")) {
				target.write(n + ".type", "SERVER_ITEMS_GIVE");
				migration.migrateMMOItem(src, o, target, n + ".items.a");
				target.write(n + ".items.a.goal", src.readString(o + ".item_amount", "1"));
			}
			else if (type.contains("QUANTUMRPG")) {
				target.write(n + ".type", "TYPE_TO_FIX");
				MigrationV6Config.justCopyConfig(src, o, target, n + ".old_config");
				migration.error(">> Object type " + type + " don't exist anymore, you'll have to fix it manually using a regular items object with an imported item/NBT tag configuration");
			}
			else {
				target.write(n + ".type", "TYPE_TO_FIX");
				MigrationV6Config.justCopyConfig(src, o, target, n + ".old_config");
				migration.error(">> Object type " + type + " doesn't exist anymore, you'll have to fix it manually");
			}
		}

		// position
		if (!target.contains(n + ".position")) { // maybe position was already written because of the conversion of an object
			MigrationV6Config.migratePosition(src, o + ".location", target, n + ".position", type == null ? true : type.contains("PLAYER"));
		}

		// post object
		if (!target.contains(n + ".goto")) { // maybe goto was already written because of the conversion of an object
			target.write(n + ".goto", src.readString(o + ".goto", null));
		}
		target.write(n + ".goto_start_branches", src.readString(o + ".goto_start_branches", null));
		target.write(n + ".goto_start_individual_branches", src.readString(o + ".goto_start_individual_branches", null));
	}

	private static String migrateCheckpointRestoreType(String value) {
		return value == null ? null : (value.equals("INDIVIDUAL") ? "INDIVIDUAL" : (value.equals("ALL_PLAYERS") ? "GLOBAL" : "NONE"));
	}

	private static void migrateMythicMobTypeOrFaction(YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		String method = src.readString(o + ".mob_id_method", "BY_NAME");
		target.write(n + "." + (method.equalsIgnoreCase("BY_NAME") ? "mobs" : "factions"), src.readStringList(o + ".mob_id", null));
	}

	private static void migrateItemsNeeded(Migration migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		if (src.contains(o + ".items")) {
			List<String> itemKeys = src.readKeysForSection(o + ".items");
			for (String k : itemKeys) {
				MigrationV8Config.migrateItem(migration, src, o + ".items." + k, target, n + ".items_needed.items." + k + ".item", false);
				target.write(n + ".items_needed.items." + k + ".goal", src.readString(o + ".items." + k + ".amount", null));
				target.write(n + ".items_needed.items." + k + ".check", src.readBoolean(o + ".items." + k + ".exact_match", false) ? ItemCheck.ExactSame : (src.readBoolean(o + ".items." + k + ".check_durability", false) ? ItemCheck.SameBase : ItemCheck.SameBase_SameDurability));
			}
			target.write(n + ".items_needed.count", src.readString(o + ".items_needed", null));
			target.write(n + ".items_needed.error_message", src.readString(o + ".items_error_message", null));
		}
	}

	private static void migrateDivergenceChat(MigrationV6Config migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		target.write(n + ".text", src.readString(o + ".text", null));
		target.write(n + ".redo_text", src.readString(o + ".redo_text", null));
		MigrationV6Conditions.migrateConditionsElement(migration, src, o + ".conditions", target, n + ".conditions");
		target.write(n + ".goto", src.readString(o + ".goto", null));
	}

	private static void migrateDivergenceObject(MigrationV6Config migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		target.write(n + ".object", src.readString(o + ".object", null));
		MigrationV6Conditions.migrateConditionsElement(migration, src, o + ".conditions", target, n + ".conditions");
		target.write(n + ".goto", src.readString(o + ".goto", null));
	}

	private static void migrateServerLogic(YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		String operation = src.readString(o + ".operation", "ADD").toUpperCase();
		if (operation.equals("ADD") || operation.equals("ADD_NUMBER") || operation.equals("ADD_RAW") || operation.equals("ADD_MULTIPLIED") || operation.equals("ADD_MODIFIED")) {
			target.write(n + ".value_formula", "{value} + " + src.readString(o + ".value", "1.0"));
		}
		else if (operation.equals("TAKE") || operation.equals("TAKE_NUMBER")) {
			target.write(n + ".value_formula", "{value} - " + src.readString(o + ".value", "1.0"));
		}
		else if (operation.equals("SET")) {
			target.write(n + ".value_formula", src.readString(o + ".value", "1.0"));
		}
	}

}
