package com.guillaumevdn.questcreator.integration.placeholderapi;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.questcreator.QuestCreator;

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
		PlaceholderAPI.registerPlaceholderHook("questcreator", new QuestCreatorPlaceholdersHook());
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
