package com.guillaumevdn.questcreator.integration.advancedmobarena;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

public class AdvancedMobArenaIntegration extends PluginIntegration {

	// base
	public QObjectType OBJECT_PLAYER_ADVANCEDMOBARENA_ARENA_FINISH = null;
	public QObjectType OBJECT_PLAYER_ADVANCEDMOBARENA_ARENA_START = null;
	public QObjectType OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_START = null;
	public QObjectType OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE = null;
	private EventsAdvancedMobArena listeners = null;

	public AdvancedMobArenaIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// object types
		OBJECT_PLAYER_ADVANCEDMOBARENA_ARENA_FINISH = QObjectType.registerType("PLAYER_ADVANCEDMOBARENA_ARENA_FINISH", ObjectPlayerAdvancedMobArenaArenaFinish.class, Category.PLAYER, CPLocation.Need.USELESS, "AdvancedMobArena");
		OBJECT_PLAYER_ADVANCEDMOBARENA_ARENA_START = QObjectType.registerType("PLAYER_ADVANCEDMOBARENA_ARENA_START", ObjectPlayerAdvancedMobArenaArenaStart.class, Category.PLAYER, CPLocation.Need.USELESS, "AdvancedMobArena");
		OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_START = QObjectType.registerType("OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_START", ObjectPlayerAdvancedMobArenaWaveStart.class, Category.PLAYER, CPLocation.Need.USELESS, "AdvancedMobArena");
		OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE = QObjectType.registerType("OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE", ObjectPlayerAdvancedMobArenaWaveComplete.class, Category.PLAYER, CPLocation.Need.USELESS, "AdvancedMobArena");
		// events
		Bukkit.getPluginManager().registerEvents(listeners = new EventsAdvancedMobArena(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationAdvancedMobArena(this);
	}

	@Override
	public void disable() {
		// object types
		OBJECT_PLAYER_ADVANCEDMOBARENA_ARENA_FINISH = OBJECT_PLAYER_ADVANCEDMOBARENA_ARENA_FINISH.unregister();
		OBJECT_PLAYER_ADVANCEDMOBARENA_ARENA_START = OBJECT_PLAYER_ADVANCEDMOBARENA_ARENA_START.unregister();
		OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_START = OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_START.unregister();
		OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE = OBJECT_PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE.unregister();
		// events
		HandlerList.unregisterAll(listeners);
		listeners = null;
		// unregister
		QuestCreator.inst().setIntegrationAdvancedMobArena(null);
	}

}
