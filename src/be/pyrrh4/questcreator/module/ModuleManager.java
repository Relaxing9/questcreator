package be.pyrrh4.questcreator.module;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.parseable.data.CompactDataLink;
import be.pyrrh4.pyrcore.lib.parseable.data.DataLink;
import be.pyrrh4.pyrcore.lib.parseable.data.RegularDataLink;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.activator.Activator;
import be.pyrrh4.questcreator.module.activator.ActivatorType;
import be.pyrrh4.questcreator.module.condition.ConditionType;
import be.pyrrh4.questcreator.module.group.Group;
import be.pyrrh4.questcreator.module.model.Model;
import be.pyrrh4.questcreator.module.model.RegModel;
import be.pyrrh4.questcreator.module.object.QObjectType;

public class ModuleManager {

	// ----------------------------------------------------------------------
	// Fields and constructor
	// ----------------------------------------------------------------------

	private Map<String, QObjectType> questObjectTypes = new HashMap<String, QObjectType>();
	private Map<String, ConditionType> conditionTypes = new HashMap<String, ConditionType>();
	private Map<String, ActivatorType> activatorTypes = new HashMap<String, ActivatorType>();
	private Map<String, Model> models = new HashMap<String, Model>();// LOWER CASE KEY
	private Map<String, Activator> activators = new HashMap<String, Activator>();// LOWER CASE KEY
	private Map<Class<? extends Activator>, Map<String, Activator>> activatorsByClass = new HashMap<Class<? extends Activator>, Map<String, Activator>>();// LOWER CASE KEY (value map)
	private Map<String, Group> groups = new HashMap<String, Group>();// LOWER CASE KEY
	private Map<String, RegModel> modelsRegistration = new HashMap<String, RegModel>();// LOWER CASE KEY

	public ModuleManager() {
	}

	// get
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

	public Map<String, Model> getModels() {
		return models;
	}

	public Model getModel(String id) {
		return id == null ? null : models.get(id.toLowerCase());
	}

	public Model getModelByName(String name, Player parser) {
		if (parser == null || name == null) return null;
		name = Utils.unformat(name);
		for (Model model : models.values()) {
			String nm = model.getName(parser);
			if (nm != null && Utils.unformat(nm).equalsIgnoreCase(name)) {
				return model;
			}
		}
		return null;
	}

	public Map<String, Activator> getActivators() {
		return activators;
	}

	public Map<Class<? extends Activator>, Map<String, Activator>> getActivatorsByClass() {
		return activatorsByClass;
	}

	public Activator getActivator(String id) {
		if (id == null) return null;
		return activators.get(id.toLowerCase());
	}

	public <T extends Activator> Map<String, T> getActivators(Class<T> activatorClass) {
		return (Map<String, T>) activatorsByClass.get(activatorClass);
	}

	public Map<String, Group> getGroups() {
		return groups;
	}

	public Group getGroup(String id) {
		if (id == null) return null;
		return groups.get(id.toLowerCase());
	}

	public Map<String, RegModel> getModelRegistration() {
		return modelsRegistration;
	}

	public RegModel getModelRegistration(String id) {
		if (id == null) return null;
		return modelsRegistration.get(id.toLowerCase());
	}

	// methods
	public void reloadConfig() {
		// clear
		models.clear();
		activators.clear();
		groups.clear();
		models.clear();
		// load models
		loadModels(new File(QuestCreator.inst().getDataFolder() + "/quests/models/"));
		// load activators
		YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/activators.yml"), "quests/activators.yml", true, true);
		for (String id : config.getKeysForSection("activators", false)) {
			id = id.toLowerCase();
			DataLink data = config.isConfigurationSection("activators." + id) ? new RegularDataLink(null, QuestCreator.inst(), "activator " + id, config, "activators." + id) : new CompactDataLink(null, QuestCreator.inst(), "activator " + id, config, "activators." + id);
			Activator activator = Activator.load(id, null, data, false, -1, EditorGUI.ICON_TECHNICAL, null);
			if (activator != null) {
				activators.put(id, activator);
				Map<String, Activator> byClass = activatorsByClass.get(activator.getClass());
				if (byClass == null) activatorsByClass.put(activator.getClass(), byClass = new HashMap<String, Activator>());
				byClass.put(id, activator);
				// log
				if (activator.getLastData().getLastError() == null) {
					QuestCreator.inst().success("Loaded quest activator " + id);
				} else {
					QuestCreator.inst().warning("Loaded quest activator " + id + " but some parts failed to load");
				}
			}
		}
		// load groups
		config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/groups.yml"), "quests/groups.yml", true, true);
		for (String id : config.getKeysForSection("activators", false)) {
			id = id.toLowerCase();
			DataLink data = config.isConfigurationSection("groups." + id) ? new RegularDataLink(null, QuestCreator.inst(), "quest group " + id, config, "groups." + id) : new CompactDataLink(null, QuestCreator.inst(), "quest group " + id, config, "groups." + id);
			Group group = new Group(id, null, false, -1, EditorGUI.ICON_GROUP, null);
			data.setComponent(group);
			group.load(data);
			groups.put(id, group);
			// log
			if (group.getLastData().getLastError() == null) {
				QuestCreator.inst().success("Loaded quest group " + id);
			} else {
				QuestCreator.inst().warning("Loaded quest group " + id + " but some parts failed to load");
			}
		}
		// load registration
		config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/registration.yml"), "quests/registration.yml", true, true);
		for (String id : config.getKeysForSection("activators", false)) {
			id = id.toLowerCase();
			DataLink data = config.isConfigurationSection("quests." + id) ? new RegularDataLink(null, QuestCreator.inst(), "registered quest " + id, config, "quests." + id) : new CompactDataLink(null, QuestCreator.inst(), "registered quest " + id, config, "quests." + id);
			RegModel regModel = new RegModel(id, null, false, -1, EditorGUI.ICON_QUEST, null);
			data.setComponent(regModel);
			regModel.load(data);
			modelsRegistration.put(id, regModel);
			// log
			if (regModel.getLastData().getLastError() == null) {
				QuestCreator.inst().success("Loaded quest model registration " + id);
			} else {
				QuestCreator.inst().warning("Loaded quest model registration " + id + " but some parts failed to load");
			}
		}
	}

	public void loadModels(File file) {
		if (file == null) return;
		// directory
		if (file.isDirectory()) {
			for (File f : file.listFiles()) {
				loadModels(f);
			}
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
					// log
					if (model.getLastData().getLastError() == null) {
						QuestCreator.inst().success("Loaded quest model " + id);
					} else {
						QuestCreator.inst().warning("Loaded quest model " + id + " but some parts failed to load");
					}
				} catch (Throwable exception) {
					QuestCreator.inst().error("Could not load quest model from file " + file.getPath() + " :");
					exception.printStackTrace();
				}
			}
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
		for (Activator activator : getActivators().values()) {
			if (activator.getLastData().getLastError() != null) activatorLoadingError.add(activator.getId());
		}
		for (Group group : getGroups().values()) {
			if (group.getLastData().getLastError() != null) groupLoadingError.add(group.getId());
		}
		for (Model model : models.values()) {
			if (exampleQuests.contains(model.getId())) continue;
			if (model.getLastData().getLastError() != null) questLoadingError.add(model.getId());
			RegModel reg = getModelRegistration(model.getId());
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
