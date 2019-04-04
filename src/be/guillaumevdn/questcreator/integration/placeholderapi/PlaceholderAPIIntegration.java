package be.guillaumevdn.questcreator.integration.placeholderapi;

import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.gcore.lib.integration.PluginIntegration;
import me.clip.placeholderapi.PlaceholderAPI;

public class PlaceholderAPIIntegration extends PluginIntegration {

	// base
	public PlaceholderAPIIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// register hook
		PlaceholderAPI.registerPlaceholderHook("questcreator", new QuestPlaceholdersHook());
		// register
		QuestCreator.inst().setIntegrationPlaceholderAPI(this);
	}

	@Override
	public void disable() {
		// unregister hook
		PlaceholderAPI.unregisterPlaceholderHook("questcreator");
		// unregister
		QuestCreator.inst().setIntegrationPlaceholderAPI(null);
	}

}
