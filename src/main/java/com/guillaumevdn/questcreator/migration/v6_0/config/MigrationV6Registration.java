package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Registration {

	static void migrateRegistration(MigrationV6Config migration, YMLMigrationReading src) throws IOException {
		File modelsRoot = migration.getPlugin().getDataFile("quest_models");
		File activatorsRoot = migration.getPlugin().getDataFile("quest_activators");
		File groupsRoot = migration.getPlugin().getDataFile("quest_groups");

		for (String modelId : src.readKeysForSection("quests")) {
			if (modelId.equalsIgnoreCase("example") || modelId.equalsIgnoreCase("example_farm_1") || modelId.equalsIgnoreCase("example_farm_2")) { // legacy
																																					// default,
																																					// ignore it
				continue;
			}
			// unknown model
			YMLConfiguration modelConfig = findModel(migration, modelsRoot, modelId);
			if (modelConfig == null) {
				migration.error("> Unknown quest model " + modelId + ", skipping");
				continue;
			}
			String o = "quests." + modelId;
			// activators
			List<String> activators = new ArrayList<>();
			for (String activator : src.readStringList(o + ".activators", new ArrayList<>())) {
				if (!new File(activatorsRoot + "/" + activator + ".yml").exists()) {
					migration.error("> Unknown (maybe removed type) quest activator " + activator + " found for model " + modelId + ", skipping");
				} else {
					activators.add(activator);
				}
			}
			if (!activators.isEmpty()) {
				modelConfig.write("activators", activators);
				modelConfig.save();
			}
			// group
			String group = src.readString(o + ".group", null);
			if (group != null) {
				File groupFile = new File(groupsRoot + "/" + group + ".yml");
				if (!groupFile.exists()) {
					migration.error("> Unknown quest group " + group + " found for model " + modelId + ", skipping");
				} else {
					YMLConfiguration groupConfig = new YMLConfiguration(migration.getPlugin(), groupFile);
					List<String> models = groupConfig.readStringList("models", new ArrayList<>());
					models.add(modelId);
					groupConfig.write("models", models);
					groupConfig.save();
				}
			}
		}
	}

	static YMLConfiguration findModel(MigrationV6Config migration, File file, String id) {
		if (file.isDirectory()) {
			for (File sub : file.listFiles()) {
				YMLConfiguration found = findModel(migration, sub, id);
				if (found != null) {
					return found;
				}
			}
		} else {
			if (file.getName().equalsIgnoreCase(id + ".yml")) {
				return new YMLConfiguration(migration.getPlugin(), file);
			}
		}
		return null;
	}

}
