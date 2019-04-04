package com.guillaumevdn.questcreator.integration.phatloots;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class PhatLootsIntegration extends PluginIntegration {

	// base
	public QObjectType OBJECT_PLAYER_PHATLOOTS_LOOT = null;
	public QObjectType OBJECT_SERVER_PHATLOOTS_LOOT = null;

	public PhatLootsIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	private Listener listeners = null;

	@Override
	public void enable() {
		// object types
		this.OBJECT_PLAYER_PHATLOOTS_LOOT = QObjectType.registerType("PLAYER_PHATLOOTS_LOOT", useDE() ? ObjectPlayerPhatlootsLootDE.class : ObjectPlayerPhatlootsLoot.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "PhatLoots");
		this.OBJECT_SERVER_PHATLOOTS_LOOT = QObjectType.registerType("SERVER_PHATLOOTS_LOOT", useDE() ? ObjectServerPhatLootsLootDE.class : ObjectServerPhatLootsLoot.class, Category.SERVER, CPLocation.Need.REQUIRED, "PhatLoots");
		// listeners
		Bukkit.getPluginManager().registerEvents(listeners = (useDE() ? new EventsPhatLootsDE() : new EventsPhatLoots()), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationPhatLoots(this);
	}

	@Override
	public void disable() {
		// object types
		this.OBJECT_PLAYER_PHATLOOTS_LOOT = OBJECT_PLAYER_PHATLOOTS_LOOT.unregister();
		this.OBJECT_SERVER_PHATLOOTS_LOOT = OBJECT_SERVER_PHATLOOTS_LOOT.unregister();
		// listeners
		if (listeners != null) {
			HandlerList.unregisterAll(listeners);
		}
		// unregister
		QuestCreator.inst().setIntegrationPhatLoots(null);
	}

	public boolean useDE() {
		try {
			return Class.forName("de.articdive.phatloots.PhatLoots") != null;
		} catch (ClassNotFoundException exception) {
			return false;
		}
	}

}
