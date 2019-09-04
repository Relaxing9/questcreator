package com.guillaumevdn.questcreator.integration.autosell;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.questcreator.QuestCreator;

public class AutoSellIntegration extends PluginIntegration {

	// base
	public AutoSellIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	private BlockBreakEventsAutoSell autoSellListeners = null;

	@Override
	public void enable() {
		// toggle events
		HandlerList.unregisterAll(QuestCreator.inst().getBlockBreakRegularListeners());
		if (autoSellListeners == null) autoSellListeners = new BlockBreakEventsAutoSell();
		Bukkit.getPluginManager().registerEvents(autoSellListeners, QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationAutoSell(this);
	}

	@Override
	public void disable() {
		// toggle listeners
		if (autoSellListeners != null) HandlerList.unregisterAll(autoSellListeners);
		autoSellListeners = null;
		Bukkit.getPluginManager().registerEvents(QuestCreator.inst().getBlockBreakRegularListeners(), QuestCreator.inst());
		// unregister
		QuestCreator.inst().setIntegrationAutoSell(null);
	}

}
