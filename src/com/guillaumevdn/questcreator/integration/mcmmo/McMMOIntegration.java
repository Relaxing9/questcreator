package com.guillaumevdn.questcreator.integration.mcmmo;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.mcrpg.ObjectServerMcRPGAbilityPointsChange;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class McMMOIntegration extends PluginIntegration {

	// base
	public ConditionType CONDITION_MCMMO_LEVEL = null;
	public ConditionType CONDITION_MCMMO_XP = null;
	public QObjectType OBJECT_PLAYER_MCMMO_LEVEL_GAIN;
	public QObjectType OBJECT_PLAYER_MCMMO_XP_GAIN;
	public QObjectType OBJECT_SERVER_MCMMO_LEVEL_CHANGE;
	public QObjectType OBJECT_SERVER_MCMMO_XP_CHANGE;

	public McMMOIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	private Listener listeners = null;

	@Override
	public void enable() {
		// condition types
		CONDITION_MCMMO_LEVEL = ConditionType.registerType("MCMMO_LEVEL", ConditionMCMMOLevel.class, false, "mcMMO");
		CONDITION_MCMMO_XP = ConditionType.registerType("MCMMO_XP", ConditionMCMMOXp.class, false, "mcMMO");
		// object types
		OBJECT_PLAYER_MCMMO_LEVEL_GAIN = QObjectType.registerType("PLAYER_MCMMO_LEVEL_GAIN", ObjectPlayerMcMMOLevelGain.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "mcMMO");
		OBJECT_PLAYER_MCMMO_XP_GAIN = QObjectType.registerType("PLAYER_MCMMO_XP_GAIN", ObjectPlayerMcMMOXpGain.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "mcMMO");
		OBJECT_SERVER_MCMMO_LEVEL_CHANGE = QObjectType.registerType("SERVER_MCMMO_LEVEL_CHANGE", ObjectServerMcMMOLevelChange.class, Category.SERVER, CPLocation.Need.USELESS, "mcMMO");
		OBJECT_SERVER_MCMMO_XP_CHANGE = QObjectType.registerType("SERVER_MCMMO_XP_CHANGE", ObjectServerMcRPGAbilityPointsChange.class, Category.SERVER, CPLocation.Need.USELESS, "mcMMO");
		// listeners
		Bukkit.getPluginManager().registerEvents(listeners = new EventsMcMMO(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationMcMMO(this);
	}

	@Override
	public void disable() {
		// condition types
		CONDITION_MCMMO_LEVEL = CONDITION_MCMMO_LEVEL.unregister();
		CONDITION_MCMMO_XP = CONDITION_MCMMO_XP.unregister();
		// object types
		OBJECT_PLAYER_MCMMO_LEVEL_GAIN = OBJECT_PLAYER_MCMMO_LEVEL_GAIN.unregister();
		OBJECT_PLAYER_MCMMO_XP_GAIN = OBJECT_PLAYER_MCMMO_XP_GAIN.unregister();
		OBJECT_SERVER_MCMMO_LEVEL_CHANGE = OBJECT_SERVER_MCMMO_LEVEL_CHANGE.unregister();
		OBJECT_SERVER_MCMMO_XP_CHANGE = OBJECT_SERVER_MCMMO_XP_CHANGE.unregister();
		// listeners
		if (listeners != null) {
			HandlerList.unregisterAll(listeners);
		}
		// unregister
		QuestCreator.inst().setIntegrationMcMMO(null);
	}

}
