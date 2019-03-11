package be.pyrrh4.questcreator.model;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.parseable.data.RegularDataLink;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.activator.Activator;
import be.pyrrh4.questcreator.model.activator.ActivatorType;
import be.pyrrh4.questcreator.model.condition.ConditionType;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.registration.GroupRegistration;
import be.pyrrh4.questcreator.model.registration.ModelRegistration;
import be.pyrrh4.questcreator.model.registration.RegistrationManager;

public class ModelManager {

	// ----------------------------------------------------------------------
	// Fields and constructor
	// ----------------------------------------------------------------------

	private Map<String, QObjectType> questObjectTypes = new HashMap<String, QObjectType>();
	private Map<String, ConditionType> conditionTypes = new HashMap<String, ConditionType>();
	private Map<String, ActivatorType> activatorTypes = new HashMap<String, ActivatorType>();
	private Map<String, Model> models = new HashMap<String, Model>();// LOWER CASE KEY
	private RegistrationManager registration = new RegistrationManager();

	public ModelManager() {
	}

	// methods
	public void reloadConfig() {
		// clear models
		models.clear();
		// load
		loadModels(new File(QuestCreator.inst().getDataFolder() + "/quests/"));
		// reload registration
		registration.reloadConfig();
	}

	// ----------------------------------------------------------------------
	// Getters
	// ----------------------------------------------------------------------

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

	public RegistrationManager getRegistration() {
		return registration;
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
					// get id and config
					String id = Utils.getFileNameWithoutExtension(file).toLowerCase();
					YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), file, null, false, true);
					// load
					Model model = new Model(id, file, null, false, -1, EditorGUI.ICON_QUEST, null);
					RegularDataLink data = new RegularDataLink(model, QuestCreator.inst(), "quest model " + id, config, "");
					model.load(data);
					models.put(id, model);
					loaded++;
					// log
					if (model.getLastData().getLastError() == null) {
						QuestCreator.inst().success("Loaded quest model " + Utils.getFileNameWithoutExtension(file));
					} else {
						QuestCreator.inst().warning("Loaded quest model " + Utils.getFileNameWithoutExtension(file) + " but some parts failed to load");
					}
				} catch (Throwable exception) {
					QuestCreator.inst().error("Could not load quest model from file " + file.getPath() + " :");
					exception.printStackTrace();
				}
			}
			return loaded;
		}
	}

	// notify errors for models and categories
	private List<String> exampleQuests = Utils.asList("example", "example_farm_1", "example_farm_2");
	public void notifyLoadingErrors(Player player) {
		// find errors
		List<String> activatorLoadingError = Utils.emptyList();
		List<String> groupLoadingError = Utils.emptyList();
		List<String> questLoadingError = Utils.emptyList();
		List<String> questRegistrationUnknown = Utils.emptyList();
		List<String> questActivatorUnknown = Utils.emptyList();
		for (Activator activator : registration.getActivators().values()) {
			if (activator.getLastData().getLastError() != null) activatorLoadingError.add(activator.getId());
		}
		for (GroupRegistration group : registration.getGroups().values()) {
			if (group.getLastData().getLastError() != null) groupLoadingError.add(group.getId());
		}
		for (Model model : models.values()) {
			if (exampleQuests.contains(model.getId())) continue;
			if (model.getLastData().getLastError() != null) questLoadingError.add(model.getId());
			ModelRegistration reg = registration.getModel(model.getId());
			if (reg == null) questRegistrationUnknown.add(model.getId());
			else if (reg.getActivators().getValue() == null || reg.getActivators().getValue().isEmpty()) questActivatorUnknown.add(model.getId());
		}
		// log
		if (activatorLoadingError.isEmpty() && groupLoadingError.isEmpty() && questLoadingError.isEmpty() && questRegistrationUnknown.isEmpty() && questActivatorUnknown.isEmpty()) return;
		QuestCreator.inst().messageError(player, "Some problems were found on loading :");
		if (!activatorLoadingError.isEmpty()) QuestCreator.inst().messageError(player, "- Error while loading activator" + Utils.getPlural(activatorLoadingError.size()) + " : <" + Utils.asNiceString(activatorLoadingError, true) + ">");
		if (!groupLoadingError.isEmpty()) QuestCreator.inst().messageError(player, "- Error while loading group" + Utils.getPlural(groupLoadingError.size()) + " : <" + Utils.asNiceString(groupLoadingError, true) + ">");
		if (!questLoadingError.isEmpty()) QuestCreator.inst().messageError(player, "- Error while loading quest model" + Utils.getPlural(questLoadingError.size()) + " : <" + Utils.asNiceString(questLoadingError, true) + ">");
		if (!questRegistrationUnknown.isEmpty()) QuestCreator.inst().messageError(player, "- Unregistered quest model" + Utils.getPlural(questRegistrationUnknown.size()) + " : <" + Utils.asNiceString(questRegistrationUnknown, true) + ">");
		if (!questActivatorUnknown.isEmpty()) QuestCreator.inst().messageError(player, "- Empty activators for quest model" + Utils.getPlural(questActivatorUnknown.size()) + " : <" + Utils.asNiceString(questActivatorUnknown, true) + ">");
		QuestCreator.inst().messageError(player, "... the above objects won't work as intended.");
	}

}
