package com.guillaumevdn.questcreator.integration.deluxechat;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.questcreator.QuestCreator;

public class DeluxeChatIntegration extends PluginIntegration {

	// base
	public DeluxeChatIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	private EventsDeluxeChat listeners = null;

	@Override
	public void enable() {
		if (listeners == null) listeners = new EventsDeluxeChat();
		Bukkit.getPluginManager().registerEvents(listeners, QuestCreator.inst());
		QuestCreator.inst().setIntegrationDeluxeChat(this);
	}

	@Override
	public void disable() {
		if (listeners != null) HandlerList.unregisterAll(listeners);
		listeners = null;
		QuestCreator.inst().setIntegrationDeluxeChat(null);
	}

}
