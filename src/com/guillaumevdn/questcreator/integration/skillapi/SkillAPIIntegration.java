package com.guillaumevdn.questcreator.integration.skillapi;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class SkillAPIIntegration extends PluginIntegration {

	// base
	public ConditionType CONDITION_SKILLAPI_CLASS = null;
	public ConditionType CONDITION_SKILLAPI_GROUP = null;
	public ConditionType CONDITION_SKILLAPI_LEVEL = null;
	public ConditionType CONDITION_SKILLAPI_POINTS = null;
	public ConditionType CONDITION_SKILLAPI_TOTALXP= null;
	public QObjectType OBJECT_PLAYER_SKILLAPI_CAST = null;
	public QObjectType OBJECT_PLAYER_SKILLAPI_UPGRADE = null;
	public QObjectType OBJECT_PLAYER_SKILLAPI_XP_GAIN = null;
	public QObjectType OBJECT_SERVER_SKILLAPI_LEVEL_CHANGE = null;
	public QObjectType OBJECT_SERVER_SKILLAPI_CLASS_PROFESS = null;
	public QObjectType OBJECT_SERVER_SKILLAPI_POINTS_CHANGE = null;
	public QObjectType OBJECT_SERVER_SKILLAPI_XP_CHANGE = null;

	public SkillAPIIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	private Listener listeners = null;

	@Override
	public void enable() {
		// condition types
		this.CONDITION_SKILLAPI_CLASS = ConditionType.registerType("SKILLAPI_CLASS", ConditionSkillAPIClass.class, false, "SkillAPI");
		this.CONDITION_SKILLAPI_GROUP = ConditionType.registerType("SKILLAPI_GROUP", ConditionSkillAPIGroup.class, false, "SkillAPI");
		this.CONDITION_SKILLAPI_LEVEL = ConditionType.registerType("SKILLAPI_LEVEL", ConditionSkillAPILevel.class, false, "SkillAPI");
		this.CONDITION_SKILLAPI_POINTS = ConditionType.registerType("SKILLAPI_POINTS", ConditionSkillAPIPoints.class, false, "SkillAPI");
		this.CONDITION_SKILLAPI_TOTALXP= ConditionType.registerType("SKILLAPI_TOTALXP", ConditionSkillAPITotalXp.class, false, "SkillAPI");
		// object types
		this.OBJECT_PLAYER_SKILLAPI_CAST = QObjectType.registerType("PLAYER_SKILLAPI_CAST", ObjectPlayerSkillAPICast.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "SkillAPI");
		this.OBJECT_PLAYER_SKILLAPI_UPGRADE = QObjectType.registerType("PLAYER_SKILLAPI_UPGRADE", ObjectPlayerSkillAPIUpgrade.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "SkillAPI");
		this.OBJECT_PLAYER_SKILLAPI_XP_GAIN = QObjectType.registerType("PLAYER_SKILLAPI_XP_GAIN", ObjectPlayerSkillAPIXpGain.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "SkillAPI");
		this.OBJECT_SERVER_SKILLAPI_LEVEL_CHANGE = QObjectType.registerType("SERVER_SKILLAPI_LEVEL_CHANGE", ObjectServerSkillAPILevelChange.class, Category.SERVER, CPLocation.Need.USELESS, "SkillAPI");
		this.OBJECT_SERVER_SKILLAPI_CLASS_PROFESS = QObjectType.registerType("SERVER_SKILLAPI_CLASS_PROFESS", ObjectServerSkillAPIClassProfess.class, Category.SERVER, CPLocation.Need.USELESS, "SkillAPI");
		this.OBJECT_SERVER_SKILLAPI_POINTS_CHANGE = QObjectType.registerType("SERVER_SKILLAPI_POINTS_CHANGE", ObjectServerSkillAPIPointsChange.class, Category.SERVER, CPLocation.Need.USELESS, "SkillAPI");
		this.OBJECT_SERVER_SKILLAPI_XP_CHANGE = QObjectType.registerType("SERVER_SKILLAPI_XP_CHANGE", ObjectServerSkillAPIXpChange.class, Category.SERVER, CPLocation.Need.USELESS, "SkillAPI");
		// listeners
		Bukkit.getPluginManager().registerEvents(listeners = new EventsSkillAPI(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationSkillAPI(this);
	}

	@Override
	public void disable() {
		// condition types
		this.CONDITION_SKILLAPI_CLASS = CONDITION_SKILLAPI_CLASS.unregister();
		this.CONDITION_SKILLAPI_GROUP = CONDITION_SKILLAPI_GROUP.unregister();
		this.CONDITION_SKILLAPI_LEVEL = CONDITION_SKILLAPI_LEVEL.unregister();
		this.CONDITION_SKILLAPI_POINTS = CONDITION_SKILLAPI_POINTS.unregister();
		this.CONDITION_SKILLAPI_TOTALXP = CONDITION_SKILLAPI_TOTALXP.unregister();
		// object types
		this.OBJECT_PLAYER_SKILLAPI_CAST = OBJECT_PLAYER_SKILLAPI_CAST.unregister();
		this.OBJECT_PLAYER_SKILLAPI_UPGRADE = OBJECT_PLAYER_SKILLAPI_UPGRADE.unregister();
		this.OBJECT_PLAYER_SKILLAPI_XP_GAIN = OBJECT_PLAYER_SKILLAPI_XP_GAIN.unregister();
		this.OBJECT_SERVER_SKILLAPI_LEVEL_CHANGE = OBJECT_SERVER_SKILLAPI_LEVEL_CHANGE.unregister();
		this.OBJECT_SERVER_SKILLAPI_CLASS_PROFESS = OBJECT_SERVER_SKILLAPI_CLASS_PROFESS.unregister();
		this.OBJECT_SERVER_SKILLAPI_POINTS_CHANGE = OBJECT_SERVER_SKILLAPI_POINTS_CHANGE.unregister();
		this.OBJECT_SERVER_SKILLAPI_XP_CHANGE = OBJECT_SERVER_SKILLAPI_XP_CHANGE.unregister();
		// listeners
		if (listeners != null) {
			HandlerList.unregisterAll(listeners);
		}
		// unregister
		QuestCreator.inst().setIntegrationSkillAPI(null);
	}

}
