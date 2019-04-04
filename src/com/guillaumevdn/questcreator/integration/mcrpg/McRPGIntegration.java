package com.guillaumevdn.questcreator.integration.mcrpg;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class McRPGIntegration extends PluginIntegration {

	// base
	public ConditionType CONDITION_MCRPG_ABILITY_POINTS = null;
	public ConditionType CONDITION_MCRPG_ABILITY_LOADOUT = null;
	public QObjectType OBJECT_PLAYER_MCRPG_ABILITY_ACTIVATE = null;
	public QObjectType OBJECT_PLAYER_MCRPG_ABILITY_UPGRADE = null;
	public QObjectType OBJECT_PLAYER_MCRPG_LEVEL_GAIN = null;
	public QObjectType OBJECT_PLAYER_MCRPG_XP_GAIN = null;
	public QObjectType OBJECT_SERVER_MCRPG_ABILITY_POINTS_CHANGE = null;

	public McRPGIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	private Listener listeners = null;

	@Override
	public void enable() {
		// condition types
		CONDITION_MCRPG_ABILITY_POINTS = ConditionType.registerType("MCRPG_ABILITY_POINTS", ConditionMcRPGAbilityPoints.class, true, "McRPG");
		CONDITION_MCRPG_ABILITY_LOADOUT = ConditionType.registerType("MCRPG_ABILITY_LOADOUT", ConditionMcRPGAbilityLoadout.class, false, "McRPG");
		// object types
		OBJECT_PLAYER_MCRPG_ABILITY_ACTIVATE = QObjectType.registerType("PLAYER_MCRPG_ABILITY_ACTIVATE", ObjectPlayerMcRPGAbilityActivate.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "McRPG");
		OBJECT_PLAYER_MCRPG_ABILITY_UPGRADE = QObjectType.registerType("PLAYER_MCRPG_ABILITY_UPGRADE", ObjectPlayerMcRPGAbilityUpgrade.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "McRPG");
		OBJECT_PLAYER_MCRPG_LEVEL_GAIN = QObjectType.registerType("PLAYER_MCRPG_LEVEL_GAIN", ObjectPlayerMcRPGLevelGain.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "McRPG");
		OBJECT_PLAYER_MCRPG_XP_GAIN = QObjectType.registerType("PLAYER_MCRPG_XP_GAIN", ObjectPlayerMcRPGExpGainEvent.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "McRPG");
		OBJECT_SERVER_MCRPG_ABILITY_POINTS_CHANGE = QObjectType.registerType("SERVER_MCRPG_ABILITY_POINTS_CHANGE", ObjectServerMcRPGAbilityPointsChange.class, Category.SERVER, CPLocation.Need.USELESS, "McRPG");
		// listeners
		Bukkit.getPluginManager().registerEvents(listeners = new EventsMcRPG(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationMcRPG(this);
	}

	@Override
	public void disable() {
		// condition types
		CONDITION_MCRPG_ABILITY_LOADOUT = CONDITION_MCRPG_ABILITY_LOADOUT.unregister();
		CONDITION_MCRPG_ABILITY_POINTS = CONDITION_MCRPG_ABILITY_POINTS.unregister();
		// object types
		OBJECT_PLAYER_MCRPG_ABILITY_ACTIVATE = OBJECT_PLAYER_MCRPG_ABILITY_ACTIVATE.unregister();
		OBJECT_PLAYER_MCRPG_ABILITY_UPGRADE = OBJECT_PLAYER_MCRPG_ABILITY_UPGRADE.unregister();
		OBJECT_SERVER_MCRPG_ABILITY_POINTS_CHANGE = OBJECT_SERVER_MCRPG_ABILITY_POINTS_CHANGE.unregister();
		OBJECT_PLAYER_MCRPG_LEVEL_GAIN = OBJECT_PLAYER_MCRPG_LEVEL_GAIN.unregister();
		OBJECT_PLAYER_MCRPG_XP_GAIN = OBJECT_PLAYER_MCRPG_XP_GAIN.unregister();
		// listeners
		if (listeners != null) {
			HandlerList.unregisterAll(listeners);
		}
		// unregister
		QuestCreator.inst().setIntegrationMcMMO(null);
	}

}
