package com.guillaumevdn.questcreator.integration.dungeonsxl;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

public class DungeonsXLIntegration extends PluginIntegration {

	// base
	public QObjectType OBJECT_PLAYER_DUNGEONSXL_DUNGEON_FINISH = null;
	public QObjectType OBJECT_PLAYER_DUNGEONSXL_DUNGEON_START = null;
	public QObjectType OBJECT_PLAYER_DUNGEONSXL_FLOOR_START = null;
	public QObjectType OBJECT_PLAYER_DUNGEONSXL_MOB_KILL = null;
	private EventsDungeonsXL listeners = null;

	public DungeonsXLIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// object types
		OBJECT_PLAYER_DUNGEONSXL_DUNGEON_FINISH = QObjectType.registerType("PLAYER_DUNGEONSXL_DUNGEON_FINISH", ObjectPlayerDungeonsXLDungeonFinish.class, Category.PLAYER, CPLocation.Need.USELESS, "DungeonsXL");
		OBJECT_PLAYER_DUNGEONSXL_DUNGEON_START = QObjectType.registerType("PLAYER_DUNGEONSXL_DUNGEON_START", ObjectPlayerDungeonsXLDungeonStart.class, Category.PLAYER, CPLocation.Need.USELESS, "DungeonsXL");
		OBJECT_PLAYER_DUNGEONSXL_FLOOR_START = QObjectType.registerType("PLAYER_DUNGEONSXL_FLOOR_START", ObjectPlayerDungeonsXLFloorStart.class, Category.PLAYER, CPLocation.Need.USELESS, "DungeonsXL");
		OBJECT_PLAYER_DUNGEONSXL_MOB_KILL = QObjectType.registerType("PLAYER_DUNGEONSXL_MOB_KILL", ObjectPlayerDungeonsXLMobKill.class, Category.PLAYER, CPLocation.Need.USELESS, "DungeonsXL");
		// events
		Bukkit.getPluginManager().registerEvents(listeners = new EventsDungeonsXL(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationDungeonsXL(this);
	}

	@Override
	public void disable() {
		// object types
		OBJECT_PLAYER_DUNGEONSXL_DUNGEON_FINISH = OBJECT_PLAYER_DUNGEONSXL_DUNGEON_FINISH.unregister();
		OBJECT_PLAYER_DUNGEONSXL_DUNGEON_START = OBJECT_PLAYER_DUNGEONSXL_DUNGEON_START.unregister();
		OBJECT_PLAYER_DUNGEONSXL_FLOOR_START = OBJECT_PLAYER_DUNGEONSXL_FLOOR_START.unregister();
		OBJECT_PLAYER_DUNGEONSXL_MOB_KILL = OBJECT_PLAYER_DUNGEONSXL_MOB_KILL.unregister();
		// events
		HandlerList.unregisterAll(listeners);
		listeners = null;
		// unregister
		QuestCreator.inst().setIntegrationDungeonsXL(null);
	}

}
