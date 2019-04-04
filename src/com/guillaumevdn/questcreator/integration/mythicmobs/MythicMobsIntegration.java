package com.guillaumevdn.questcreator.integration.mythicmobs;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class MythicMobsIntegration extends PluginIntegration {

	// base
	public QObjectType OBJECT_PLAYER_MYTHICMOBS_KILL = null;
	public QObjectType OBJECT_SERVER_MYTHICMOBS_SPAWN = null;

	public MythicMobsIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	private Listener listeners = null;

	@Override
	public void enable() {
		// object types
		OBJECT_PLAYER_MYTHICMOBS_KILL = QObjectType.registerType("PLAYER_MYTHICMOBS_KILL", ObjectPlayerMythicMobsKill.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "MythicMobs");
		OBJECT_SERVER_MYTHICMOBS_SPAWN = QObjectType.registerType("SERVER_MYTHICMOBS_SPAWN", ObjectServerMythicMobsSpawn.class, Category.SERVER, CPLocation.Need.REQUIRED, "MythicMobs");
		// listeners
		Bukkit.getPluginManager().registerEvents(listeners = new EventsMythicMobs(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationMythicMobs(this);
	}

	@Override
	public void disable() {
		// object types
		this.OBJECT_PLAYER_MYTHICMOBS_KILL = OBJECT_PLAYER_MYTHICMOBS_KILL.unregister();
		this.OBJECT_SERVER_MYTHICMOBS_SPAWN = OBJECT_SERVER_MYTHICMOBS_SPAWN.unregister();
		// listeners
		if (listeners != null) {
			HandlerList.unregisterAll(listeners);
		}
		// unregister
		QuestCreator.inst().setIntegrationMythicMobs(null);
	}

}
