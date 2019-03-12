package be.pyrrh4.questcreator.model.registration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.parseable.data.CompactDataLink;
import be.pyrrh4.pyrcore.lib.parseable.data.DataLink;
import be.pyrrh4.pyrcore.lib.parseable.data.RegularDataLink;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.activator.Activator;

public class RegistrationManager {

	// base
	private Map<String, Activator> activators = new HashMap<String, Activator>();
	private Map<Class<? extends Activator>, Map<String, Activator>> activatorsByClass = new HashMap<Class<? extends Activator>, Map<String, Activator>>();
	private Map<String, GroupRegistration> groups = new HashMap<String, GroupRegistration>();
	private Map<String, ModelRegistration> models = new HashMap<String, ModelRegistration>();

	// get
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

	public Map<String, GroupRegistration> getGroups() {
		return groups;
	}

	public GroupRegistration getGroup(String id) {
		if (id == null) return null;
		return groups.get(id.toLowerCase());
	}

	public Map<String, ModelRegistration> getModels() {
		return models;
	}

	public ModelRegistration getModel(String id) {
		if (id == null) return null;
		return models.get(id.toLowerCase());
	}

	// methods
	public void reloadConfig() {
		// clear
		activators.clear();
		groups.clear();
		models.clear();
		// load file
		YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests.yml"), "quests.yml", true, true);
		// activators
		for (String id : config.getKeysForSection("activators", false)) {
			id = id.toLowerCase();
			DataLink data = config.isConfigurationSection("activators." + id) ? new RegularDataLink(null, QuestCreator.inst(), "activator " + id, config, "activators." + id) : new CompactDataLink(null, QuestCreator.inst(), "activator " + id, config, "activators." + id);
			Activator activator = Activator.load(id, null, data, false, -1, EditorGUI.ICON_TECHNICAL, null);
			if (activator != null) {
				activators.put(id, activator);
				Map<String, Activator> byClass = activatorsByClass.get(activator.getClass());
				if (byClass == null) activatorsByClass.put(activator.getClass(), byClass = new HashMap<String, Activator>());
				byClass.put(id, activator);
			}
		}
		// groups
		for (String id : config.getKeysForSection("groups", false)) {
			id = id.toLowerCase();
			DataLink data = config.isConfigurationSection("groups." + id) ? new RegularDataLink(null, QuestCreator.inst(), "quest group " + id, config, "groups." + id) : new CompactDataLink(null, QuestCreator.inst(), "quest group " + id, config, "groups." + id);
			GroupRegistration group = new GroupRegistration(id, null, false, -1, EditorGUI.ICON_GROUP, null);
			data.setComponent(group);
			group.load(data);
			groups.put(id, group);
		}
		// registered models
		for (String id : config.getKeysForSection("quests", false)) {
			id = id.toLowerCase();
			DataLink data = config.isConfigurationSection("quests." + id) ? new RegularDataLink(null, QuestCreator.inst(), "registered quest " + id, config, "quests." + id) : new CompactDataLink(null, QuestCreator.inst(), "registered quest " + id, config, "quests." + id);
			ModelRegistration model = new ModelRegistration(id, null, false, -1, EditorGUI.ICON_QUEST, null);
			data.setComponent(model);
			model.load(data);
			models.put(id, model);
		}
	}

	public void save() {
		// load file
		YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests.yml"), "quests.yml", true, true);
		// activators
		for (Activator activator : activators.values()) {
			activator.save(new RegularDataLink(activator, QuestCreator.inst(), "activator " + activator.getId(), config, "activators." + activator.getId()));
		}
		// groups
		for (GroupRegistration group : groups.values()) {
			group.save(new RegularDataLink(group, QuestCreator.inst(), "group " + group.getId(), config, "groups." + group.getId()));
		}
		// models
		for (ModelRegistration model : models.values()) {
			model.save(new RegularDataLink(model, QuestCreator.inst(), "registered quest " + model.getId(), config, "quests." + model.getId()));
		}
	}

}
