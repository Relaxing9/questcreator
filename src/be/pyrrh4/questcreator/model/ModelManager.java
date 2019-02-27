package be.pyrrh4.questcreator.model;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.util.ServerVersion;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.category.Category;
import be.pyrrh4.questcreator.model.category.activator.ActivatorType;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorNPC;
import be.pyrrh4.questcreator.model.condition.ConditionType;
import be.pyrrh4.questcreator.model.object.QObjectType;

public class ModelManager {

	// ----------------------------------------------------------------------
	// Fields and constructor
	// ----------------------------------------------------------------------

	private Map<String, QObjectType> questObjectTypes = new HashMap<String, QObjectType>();
	private Map<String, ConditionType> conditionTypes = new HashMap<String, ConditionType>();
	private Map<String, ActivatorType> activatorTypes = new HashMap<String, ActivatorType>();
	private Map<String, Model> models = new HashMap<String, Model>();// LOWER CASE KEY
	private Map<String, Category> categories = new HashMap<String, Category>();// LOWER CASE KEY

	public ModelManager() {
	}

	// methods
	public void reloadConfig() {
		// clear models
		models.clear();
		categories.clear();
		// load
		loadModels(new File(QuestCreator.inst().getDataFolder() + "/quests/"));
		// load categories
		YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/categories.yml"), "categories.yml", true, true);
		for (String id : config.getKeysForSection("categories", false)) {
			Category category = new Category(id.toLowerCase());
			category.loadSettings(config, "categories." + id);
			categories.put(id.toLowerCase(), category);
			QuestCreator.inst().success("Loaded category " + id.toLowerCase());
		}
		// load compact NPC categories
		for (String id : config.getKeysForSection("compact_npc_categories", false)) {
			if (Utils.isInteger(id)) {
				final int npcId = Integer.parseInt(id);
				Category category = new Category("compact_npc_" + id.toLowerCase()) {
					@Override
					public void loadSettings(YMLConfiguration config, String configRoot) {
						// load settings
						loadSuper(config, configRoot);
						// load activator (root config path)
						ActivatorNPC activator = new ActivatorNPC(this, "activator", npcId);
						activator.loadSettings(config, configRoot);
						setActivator(activator);
						loadResult().setError(activator.loadResult().getError());
					}
				};
				category.loadSettings(config, "compact_npc_categories." + id);
				categories.put(category.getId(), category);
				QuestCreator.inst().success("Loaded compact NPC category for NPC " + npcId);
			}
		}
	}

	// ----------------------------------------------------------------------
	// Getters
	// ----------------------------------------------------------------------

	public Map<String, Category> getCategories() {
		return categories;
	}

	public Category getCategory(String id) {
		return id == null ? null : categories.get(id.toLowerCase());
	}

	/**
	 * @return a map containing all the quest models
	 */
	public Map<String, Model> getModels() {
		return models;
	}

	/**
	 * @param id the model id
	 * @return the quest model with the specified id, or null if none
	 */
	public Model getModel(String id) {
		return id == null ? null : models.get(id.toLowerCase());
	}

	/**
	 * @param name the model display name
	 * @return the quest model with the specified display name, or null if none
	 */
	public Model getModelByName(Player player, String name) {
		if (player == null || name == null) return null;
		name = Utils.unformat(name);
		for (Model model : models.values()) {
			String nm = model.getName(player);
			if (nm != null && Utils.unformat(nm).equalsIgnoreCase(name)) {
				return model;
			}
		}
		return null;
	}

	/**
	 * Use {@link QObjectType#values()} to get the types
	 * <br/>Use {@link QObjectType#registerType} to register new types
	 */
	@Deprecated
	public Map<String, QObjectType> getQuestObjectTypes() {
		return questObjectTypes;
	}

	/**
	 * Use {@link ConditionType#values()} to get the types
	 * <br/>Use {@link ConditionType#registerType} to register new types
	 */
	@Deprecated
	public Map<String, ConditionType> getConditionTypes() {
		return conditionTypes;
	}

	/**
	 * Use {@link ActivatorType#values()} to get the types
	 * <br/>Use {@link ActivatorType#registerType} to register new types
	 */
	@Deprecated
	public Map<String, ActivatorType> getActivatorTypes() {
		return activatorTypes;
	}

	// ----------------------------------------------------------------------
	// Methods
	// ----------------------------------------------------------------------

	/**
	 * Load models from folder
	 * @param file the file or folder to check
	 * @return the amount of models loaded in this file or folder
	 */
	public int loadModels(File file) {
		return loadModels(file, 0);
	}

	private int loadModels(File file, int loaded) {
		// invalid file
		if (file == null) {
			return 0;
		}
		// directory
		if (file.isDirectory()) {
			for (File f : file.listFiles()) {
				loaded += loadModels(f, loaded);
			}
			return loaded;
		}
		// quest file
		else {
			if (file.exists() && file.isFile() && file.getName().toLowerCase().endsWith(".yml")) {
				try {
					LoadResult<Model> result = loadModel(file);
					if (result.getResult() != null) {
						models.put(result.getResult().getId().toLowerCase(), result.getResult());
						loaded++;
						if (result.getError() == null) {
							QuestCreator.inst().success("Loaded quest model " + Utils.getFileNameWithoutExtension(file));
						} else {
							QuestCreator.inst().warning("Loaded quest model " + Utils.getFileNameWithoutExtension(file) + " but some parts failed to load");
						}
					} else {
						//result.logError();
					}
				} catch (Throwable exception) {
					QuestCreator.inst().error("Could not load quest model from file " + file.getPath() + " :");
					exception.printStackTrace();
				}
			}
			return loaded;
		}
	}

	/**
	 * Load a quest model from a file
	 * @file a valid .yml file
	 * @return null if succeed, or a string containing the error message
	 */
	private LoadResult<Model> loadModel(File file) {
		// get id and config
		String id = Utils.getFileNameWithoutExtension(file).toLowerCase();
		YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), file, null, false, true);

		// version
		if (config.contains("server_versions")) {
			List<String> versions = Utils.split(",", config.getString("server_versions", null), false);
			if (!versions.contains(ServerVersion.CURRENT.toString())) {
				LoadResult<Model> result = new LoadResult<Model>(file.getName());
				return result.setError("version isn't allowed");
			}
		}

		// initialize model
		Model model = new Model(id, file);
		model.loadResult().setConfigErrorPrefix(file.getName());
		model.loadSettings(config, "");

		// return
		return model.loadResult();
	}

	// notify errors for models and categories
	private List<String> exampleQuests = Utils.asList("example", "example_farm_1", "example_farm_2");
	public void notifyLoadingErrors(Player player) {
		List<String> errorCategories = Utils.emptyList(), errorModels = Utils.emptyList(), missingCategories = Utils.emptyList();
		for (Category category : categories.values()) {
			if (category.loadResult().getError() != null) {
				errorCategories.add(category.getId());
			}
		}
		for (Model model : models.values()) {
			if (exampleQuests.contains(model.getId())) continue;
			if (model.loadResult().getError() != null) {
				errorModels.add(model.getId());
			} else if (model.getCategory(null) == null) {
				missingCategories.add(model.getId());
			}
		}
		if (!errorCategories.isEmpty()) {
			QuestCreator.inst().messageError(player, (errorModels.size() > 1 ? "Those categories were" : "This category was") + " loaded with errors and won't work as intended : <" + Utils.asNiceString(errorCategories, true) + ">");
		}
		if (!errorModels.isEmpty()) {
			QuestCreator.inst().messageError(player, (errorModels.size() > 1 ? "Those quest models were" : "This quest model was") + " loaded with errors and won't work as intended : <" + Utils.asNiceString(errorModels, true) + ">");
		}
		if (!missingCategories.isEmpty()) {
			QuestCreator.inst().messageError(player, (missingCategories.size() > 1 ? "Those quest models are" : "This quest model is") + " not in any category and won't start in any way : <" + Utils.asNiceString(missingCategories, true) + ">");
		}
	}

}
