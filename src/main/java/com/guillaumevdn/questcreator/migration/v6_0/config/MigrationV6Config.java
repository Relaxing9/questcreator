package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.bukkit.Bukkit;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.configuration.file.YMLError;
import com.guillaumevdn.gcore.lib.file.FileUtils;
import com.guillaumevdn.gcore.lib.file.ResourceExtractor;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.migration.BackupBehavior;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.lib.migration.SilentFail;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;
import com.guillaumevdn.gcore.migration.v8_0.config.MigrationV8Config;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Config extends Migration {

	public MigrationV6Config() {
		super(QuestCreator.inst(), "v5", "v5 -> v6 (config)", "data_v6/migrated_v6.0.0_config.DONTREMOVE");
	}

	@Override
	public boolean mustMigrate() {
		return super.mustMigrate()
				&& Stream.of("quests/activators.yml", "quests/registration.yml", "plugin_log.log", "texts.yml", "list_conditions.yml", "list_objects.yml")
						.anyMatch(path -> new File(getPluginFolder() + "/" + path).exists());
	}

	@Override
	protected void doMigrate() throws Throwable {
		// init QC serializers
		SerializerQC.QUEST_PATH_OBJECT.getGsonAdapter();

		// make sure all .yml files can be loaded with our new replacer
		List<String> errors = new ArrayList<>();
		attemptFilesOperation("making sure all files can be loaded by the new YAML parser", "file", BackupBehavior.RESTORE, getPluginFolder(),
				filterYMLIfNotOneOf("list_conditions.yml", "list_objects.yml", "texts.yml"), file -> {
					try {
						new YMLConfiguration(getPlugin(), file);
					} catch (Throwable cause) {
						YMLError causeYML = ObjectUtils.findCauseOrNull(cause, YMLError.class);
						YMLError causeConfig = ObjectUtils.findCauseOrNull(cause, YMLError.class);
						List<String> errs = CollectionUtils.asList("This file can't be loaded with the new YAML parser : " + file.getPath());
						if (causeYML != null || causeConfig != null) {
							errs.add((causeYML != null ? causeYML : causeConfig).getMessage());
							errors.addAll(errs);
						} else {
							fail(errs, cause, BackupBehavior.RESTORE);
							throw new SilentFail();
						}
					}
				});

		attemptOperation("making sure all files can be loaded by the new YAML parser", BackupBehavior.RESTORE, () -> {
			if (!errors.isEmpty()) {
				fail(errors, null, BackupBehavior.RESTORE);
				throw new SilentFail();
			}
		});

		// extract new default configs
		attemptOperation("extracting default configs", BackupBehavior.RESTORE, () -> {
			if (!FileUtils.delete(getPluginFolder())) {
				fail("couldn't delete current folder", null, BackupBehavior.RESTORE);
				throw new SilentFail();
			}
			new ResourceExtractor(getPlugin(), getPluginFolder(), "resources/").extract(false, true);
		});

		// config
		attemptOperation("converting config.yml", BackupBehavior.RESTORE, () -> {
			File oldConfigFile = new File(getBackupFolder() + "/config.yml");
			if (oldConfigFile.exists()) {
				YMLConfiguration oldConfig = new YMLConfiguration(getPlugin(), oldConfigFile);
				YMLConfiguration config = new YMLConfiguration(getPlugin(), new File(getPluginFolder() + "/config.yml"));
				// data
				if (oldConfig.readString("data.backend", "").equalsIgnoreCase("MYSQL")) {
					config.write("data_backend.questcreator_quests_v6", "MYSQL");
					config.write("data_backend.questcreator_users_v6", "MYSQL");
				}
				// misc
				if (oldConfig.readBoolean("delay_quest_load", false)) {
					config.write("delay_loading_seconds", 5);
				}
				int cancelDelay = oldConfig.readInteger("cancel_delay", -1);
				if (cancelDelay > 0) {
					config.write("inactive_quest_cancel_minutes", cancelDelay);
				}
				int maxPerPlayer = oldConfig.readInteger("max_active_quests_player", 10);
				if (maxPerPlayer != 10) {
					config.write("max_concurrent_quests_per_player", CollectionUtils.asList(maxPerPlayer <= 0 ? "9999" : "" + maxPerPlayer));
				}
				int journalSlot = oldConfig.readInteger("quest_journal_hotbar_slot", -1);
				if (journalSlot >= 0 && journalSlot <= 8) {
					config.write("hotbar_journal_slot", journalSlot);
				}
				config.write("main_gui", oldConfig.readString("main_gui", "main"));
				config.write("concurrent_event_progression", oldConfig.readBoolean("allow_concurrent_quests_progression", true));
				config.write("camera_mode_lock_view", oldConfig.readBoolean("camera_mode_lock_view", true));
				config.write("camera_mode_task_ticks", oldConfig.readInteger("camera_mode_refresh_ticks", 20));
				config.write("dynmap_quest_marker_icon", oldConfig.readString("dynmap_quest_marker_icon", "exclamation"));
				config.write("time_limit_reminder_seconds", oldConfig.readIntegerList("time_limit_reminder",
						CollectionUtils.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 30, 60, 120, 180, 240, 300, 600, 1800, 3600, 7200)));
				if (oldConfig.contains("disallowed_server_commands_perform")) {
					List<String> disallowedCommands = config.readStringList("disallowed_object_commands", new ArrayList<>());
					disallowedCommands.addAll(oldConfig.readStringList("disallowed_server_commands_perform", null));
					config.write("disallowed_object_commands", disallowedCommands);
				}
				config.write("confirm_gui.on_stop_quest", oldConfig.readBoolean("gui.confirm_gui.enabled_for_quest_cancel", true));
				config.write("confirm_gui.on_leave_coop_quest", oldConfig.readBoolean("gui.confirm_gui.enabled_for_quest_quitcoop", true));
				config.write("confirm_gui.on_start_quest", oldConfig.readBoolean("gui.confirm_gui.enabled_for_quest_start", true));
				config.save();
				// quest points categories
				for (String category : oldConfig.readKeysForSection("quest_points_category_names")) {
					ensurePointsCategoryExistence(category, oldConfig.readString("quest_points_category_names." + category, null));
				}
				// default variables
				YMLConfiguration defaultVariables = getPlugin().loadConfigurationFile("default_variables.yml");
				for (String variable : oldConfig.readKeysForSection("default_variables_values")) {
					defaultVariables.write(variable, oldConfig.readString("default_variables_values." + variable, null));
				}
				defaultVariables.save();
			}
		});

		// global variables
		attemptOperation("converting global_variables.yml", BackupBehavior.RESTORE, () -> {
			File oldGlobalVariablesFile = new File(getBackupFolder() + "/global_variables.yml");
			if (oldGlobalVariablesFile.exists()) {
				YMLMigrationReading oldGlobalVariables = new YMLMigrationReading(getPlugin(), oldGlobalVariablesFile);
				YMLConfiguration globalVariables = getPlugin().loadConfigurationFile("global_variables.yml");
				for (String variable : oldGlobalVariables.readKeysForSection("global_variables")) {
					globalVariables.write(variable, oldGlobalVariables.readString("global_variables." + variable, null));
				}
				globalVariables.save();
			}
		});

		// global conditions
		attemptFromBackupSingleYMLFileToMultiple("condition", BackupBehavior.RESTORE, "quests/conditions.yml", "conditions", "global_conditions",
				(src, o, target) -> MigrationV6Conditions.migrateGlobalCondition(this, src, o, target), "money_100");

		// guis
		attemptYMLFilesOperation("gui", BackupBehavior.RESTORE, "guis", "guis", (src, target) -> MigrationV6GUIs.migrateGUI(this, src, target),
				"gui_group_example_farm");

		// groups
		attemptFromBackupSingleYMLFileToMultiple("group", BackupBehavior.RESTORE, "quests/groups.yml", "groups", "quest_groups",
				(src, o, target) -> MigrationV6Groups.migrateGroup(this, src, o, target));

		// activators
		attemptFromBackupSingleYMLFileToMultiple("activator", BackupBehavior.RESTORE, "quests/activators.yml", "activators", "quest_activators",
				(src, o, target) -> MigrationV6Activators.migrateActivator(this, src, o, target));

		// pools
		attemptFromBackupSingleYMLFileToMultiple("pool", BackupBehavior.RESTORE, "quests/pools.yml", "pools", "quest_pools",
				(src, o, target) -> MigrationV6Pools.migratePool(this, src, o, target), "example_daily_pool");

		// models
		attemptYMLFilesOperation("model", BackupBehavior.RESTORE, "quests/models", "quest_models",
				(src, target) -> MigrationV6Models.migrateModel(this, src, target), "example", "example_farm_1", "example_farm_2");

		// registration
		attemptOperation("converting quest registration", BackupBehavior.RESTORE, () -> {
			File oldRegistration = new File(getBackupFolder() + "/quests/registration.yml");
			if (oldRegistration.exists()) {
				MigrationV6Registration.migrateRegistration(this, new YMLMigrationReading(getPlugin(), oldRegistration));
			}
		});

		// data is another migration, so we don't have to remigrate files if it fails
	}

	private void ensurePointsCategoryExistence(String category, String displayName) {
		YMLConfiguration categories = getPlugin().loadConfigurationFile("points_categories.yml");
		if (!categories.contains(category)) {
			categories.write(category + ".name", displayName != null ? displayName : category);
			categories.save();
		}
	}

	static String ensureSimpleParticleScriptExistence(String particle) throws IOException {
		String scriptId = "single_" + particle.toLowerCase();
		File file = GCore.inst().getDataFile("particle_scripts/" + scriptId + ".txt");
		if (!file.exists()) {
			file.createNewFile();
			try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
				writer.write("# ----------------------------------------------------------------------------------------------------\n"
						+ "# Configuration file for GCore\n" + "# More information can be found in the documentation\n"
						+ "# ----------------------------------------------------------------------------------------------------\n\n"
						+ "# Single particle script for " + particle + "\n\n" + "display(" + particle + ", baseX, baseY, baseZ, 1)\n" + "wait_ticks(30)\n");
			}
		}
		return scriptId;
	}

	public static void justCopyConfig(YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		if (src.isConfigurationSection(o)) {
			for (String key : src.readKeysForSection(o)) {
				justCopyConfig(src, o + "." + key, target, n + "." + key);
			}
		} else {
			target.write(n, src.readString(o, null));
		}
	}

	private static final Map<String, String> OPERATIONS_TO_LOGIC = CollectionUtils.asMap("LESS_THAN", "<", "LESS_OR_EQUALS", "<=", "EQUALS", "=",
			"MORE_OR_EQUALS", ">=", "MORE_THAN", ">", "DIFFERENT", "!=");

	static String operationToLogic(String placeholder, String operation, String value) {
		String logicSign = operation == null ? null : OPERATIONS_TO_LOGIC.get(operation.trim().toUpperCase());
		return placeholder + " " + (logicSign != null ? logicSign : "=") + " " + value;
	}

	static void migrateItemMatch(Migration migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n,
			String pathOldAdapterGoalMultiplier) {
		// item
		MigrationV8Config.migrateItem(migration, src, o, target, n + ".item", false);
		// match
		target.write(n + ".check", src.readBoolean(o + ".exact_match", false) ? ItemCheck.ExactSame
				: (src.readBoolean(o + ".check_durability", false) ? ItemCheck.SameBase : ItemCheck.SameBase_SameDurability));
		// amount
		if (pathOldAdapterGoalMultiplier != null) {
			String amount = src.readString(o + ".amount", null);
			Double amountD = NumberUtils.doubleOrNull(amount);
			Double multiplierD = NumberUtils.doubleOrNull(src.readString(pathOldAdapterGoalMultiplier, null));
			target.write(n + ".goal", amountD == null || multiplierD == null ? amount : String.valueOf(amountD * multiplierD));
		} else {
			target.write(n + ".goal", src.readString(o + ".amount", null));
		}
	}

	static void migrateItemObjective(Migration migration, YMLMigrationReading src, String o, YMLMigrationWriting target, String n,
			String pathOldAdapterGoalMultiplier) {
		// item
		MigrationV8Config.migrateItem(migration, src, o, target, n + ".item", false);
		// match
		target.write(n + ".check", src.readBoolean(o + ".exact_match", false) ? ItemCheck.ExactSame
				: (src.readBoolean(o + ".check_durability", false) ? ItemCheck.SameBase : ItemCheck.SameBase_SameDurability));
		// amount
		if (pathOldAdapterGoalMultiplier != null) {
			String amount = src.readString(o + ".amount", null);
			Double amountD = NumberUtils.doubleOrNull(amount);
			Double multiplierD = NumberUtils.doubleOrNull(src.readString(pathOldAdapterGoalMultiplier, null));
			target.write(n + ".goal", amountD == null || multiplierD == null ? amount : String.valueOf(amountD * multiplierD));
		} else {
			target.write(n + ".goal", src.readString(o + ".amount", null));
		}
		// take
		target.write(n + ".take", src.readString(o + ".remove_after_action", null));
	}

	void migrateMMOItem(YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		String type = src.readString(o + ".item_type", null);
		String id = src.readString(o + ".item_id", null);
		try {
			if (!Bukkit.getPluginManager().isPluginEnabled("MMOItems")) {
				throw new Error("plugin not enabled");
			}
			target.write(n, MMOItemsUtils.buildItem(type, id));
		} catch (Throwable error) {
			justCopyConfig(src, o, target, n + ".old_config");
			error("Couldn't migrate MMOItems item '" + type + "/" + id + "' in " + src.getLogFilePath() + " at path " + o + ", you'll need to fix it manually",
					error != null && !(error instanceof NullPointerException) && !"plugin not enabled".equals(error.getMessage()) ? error : null);
		}
	}

	static void migrateEntity(YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		target.write(n + ".types", src.readStringList(o + ".type", null));
		target.write(n + ".names", src.readStringList(o + ".name", null));
		target.write(n + ".colors", src.readStringList(o + ".color", null));
	}

	private static final List<String> EMPTY = new ArrayList<>();

	static void migrateMixEntities(YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		List<String> types = new ArrayList<>();
		List<String> names = new ArrayList<>();
		List<String> colors = new ArrayList<>();
		for (String key : src.readKeysForSection(o)) {
			types.addAll(src.readStringList(o + "." + key + ".type", EMPTY));
			names.addAll(src.readStringList(o + "." + key + ".name", EMPTY));
			colors.addAll(src.readStringList(o + "." + key + ".color", EMPTY));
		}
		target.write(n + ".types", types.isEmpty() ? null : types);
		target.write(n + ".names", names.isEmpty() ? null : names);
		target.write(n + ".colors", colors.isEmpty() ? null : colors);
	}

	static void migrateNotify(YMLMigrationWriting target, String n, List<String> message, String actionbar, String bossbar, String title,
			YMLConfiguration soundFrom, String soundFromPath) {
		if (message != null) {
			target.write(n + ".message", message);
		}
		if (actionbar != null) {
			target.write(n + ".actionbar", actionbar);
			target.write(n + ".actionbar_duration", "10 SECOND");
		}
		if (bossbar != null) {
			target.write(n + ".bossbar", bossbar);
			target.write(n + ".bossbar_color", "BLUE");
			target.write(n + ".bossbar_style", "SOLID");
			target.write(n + ".bossbar_duration", "10 SECOND");
		}
		if (title != null) {
			target.write(n + ".title", title);
			target.write(n + ".title_fade_in", "10 TICK");
			target.write(n + ".title_duration", "4 SECOND");
			target.write(n + ".title_fade_out", "10 TICK");
		}
		if (soundFrom != null && soundFrom.contains(soundFromPath)) {
			if (soundFrom.isConfigurationSection(soundFromPath)) {
				target.write(n + ".sound", soundFrom.readString(soundFromPath + ".type", null));
				target.write(n + ".sound_volume", soundFrom.readString(soundFromPath + ".volume", null));
				target.write(n + ".sound_pitch", soundFrom.readString(soundFromPath + ".pitch", null));
			} else {
				target.write(n + ".sound", soundFrom.readString(soundFromPath, null));
			}
		}
	}

	static void migratePosition(YMLMigrationReading src, String o, YMLMigrationWriting target, String n, boolean allowPointTolerance) {
		if (src.contains(o + ".player_relative_base")) {
			target.write(n + ".type", "PLAYER_RELATIVE_SINGLE");
			target.write(n + ".location.horizontal_angle", src.readString(o + ".player_relative_base.horizontal_angle", null));
			target.write(n + ".location.distance", src.readString(o + ".player_relative_base.distance", null));
			target.write(n + ".location.vertical_offset", src.readString(o + ".player_relative_base.vertical_offset", null));
			if (allowPointTolerance) {
				target.write(n + ".point_tolerance", "LENIENT");
			}
		} else {
			String base = src.readString(o + ".base", null);
			String near = src.readString(o + ".near", null);
			String away = src.readString(o + ".away", null);
			String bound = src.readString(o + ".bound", null);
			String world = src.readString(o + ".world", null);
			String worldguardRegion = src.readString(o + ".worldguardRegion", null);
			if (world != null && base == null && near == null && away == null && bound == null && worldguardRegion == null) {
				target.write(n + ".type", "WORLDS");
				target.write(n + ".world", world);
			} else if (world != null && worldguardRegion != null && base == null && near == null && away == null && bound == null) {
				target.write(n + ".type", "WORLDGUARD_REGION_INSIDE");
				target.write(n + ".world", world);
				target.write(n + ".region", worldguardRegion);
			} else if (base != null && near == null && away == null && bound == null && world == null && worldguardRegion == null) {
				target.write(n + ".type", "SINGLE");
				target.write(n + ".location", base);
				if (allowPointTolerance) {
					target.write(n + ".point_tolerance", "LENIENT");
				}
			} else if (base != null && bound != null && near == null && away == null && world == null && worldguardRegion == null) {
				target.write(n + ".type", "AREA_INSIDE");
				target.write(n + ".bound1", base);
				target.write(n + ".bound2", bound);
			} else if (base != null && near != null && away == null && bound == null && world == null && worldguardRegion == null) {
				target.write(n + ".type", "SPHERE_INSIDE");
				target.write(n + ".center", base);
				target.write(n + ".radius", near);
			} else if (base != null && away != null && near == null && bound == null && world == null && worldguardRegion == null) {
				target.write(n + ".type", "SPHERE_OUTSIDE");
				target.write(n + ".center", base);
				target.write(n + ".radius", away);
			}
		}
	}

	static void migratePositionReverse(YMLMigrationReading src, String o, YMLMigrationWriting target, String n) {
		if (src.contains(o + ".player_relative_base")) {
			target.write(n + ".type", "PLAYER_RELATIVE_SPHERE_OUTSIDE");
			target.write(n + ".center.horizontal_angle", src.readString(o + ".player_relative_base.horizontal_angle", null));
			target.write(n + ".center.distance", src.readString(o + ".player_relative_base.distance", null));
			target.write(n + ".center.vertical_offset", src.readString(o + ".player_relative_base.vertical_offset", null));
			target.write(n + ".radius", 2.0);
		} else {
			String base = src.readString(o + ".base", null);
			String near = src.readString(o + ".near", null);
			String away = src.readString(o + ".away", null);
			String bound = src.readString(o + ".bound", null);
			String world = src.readString(o + ".world", null);
			String worldguardRegion = src.readString(o + ".worldguardRegion", null);
			if (world != null && base == null && near == null && away == null && bound == null && worldguardRegion == null) {
				target.write(n + ".type", "REGION_OUTSIDE");
				target.write(n + ".bound1", world + ",-1000000000,0,-1000000000");
				target.write(n + ".bound2", world + ",1000000000,255,1000000000");
			} else if (world != null && worldguardRegion != null && base == null && near == null && away == null && bound == null) {
				target.write(n + ".type", "WORLDGUARD_REGION_OUTSIDE");
				target.write(n + ".world", world);
				target.write(n + ".region", worldguardRegion);
			} else if (base != null && near == null && away == null && bound == null && world == null && worldguardRegion == null) {
				target.write(n + ".type", "SPHERE_OUTSIDE");
				target.write(n + ".center", base);
				target.write(n + ".radius", 2.0);
			} else if (base != null && bound != null && near == null && away == null && world == null && worldguardRegion == null) {
				target.write(n + ".type", "REGION_OUTSIDE");
				target.write(n + ".bound1", base);
				target.write(n + ".bound2", bound);
			} else if (base != null && near != null && away == null && bound == null && world == null && worldguardRegion == null) {
				target.write(n + ".type", "SPHERE_OUTSIDE");
				target.write(n + ".center", base);
				target.write(n + ".radius", near);
			} else if (base != null && away != null && near == null && bound == null && world == null && worldguardRegion == null) {
				target.write(n + ".type", "SPHERE_INSIDE");
				target.write(n + ".center", base);
				target.write(n + ".radius", away);
			}
		}
	}

}
