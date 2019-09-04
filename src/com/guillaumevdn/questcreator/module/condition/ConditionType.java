package com.guillaumevdn.questcreator.module.condition;

import java.lang.reflect.Constructor;
import java.util.List;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.util.ServerVersion;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.type.ConditionDayOfWeek;
import com.guillaumevdn.questcreator.module.condition.type.ConditionGameTime;
import com.guillaumevdn.questcreator.module.condition.type.ConditionItems;
import com.guillaumevdn.questcreator.module.condition.type.ConditionLocation;
import com.guillaumevdn.questcreator.module.condition.type.ConditionMoney;
import com.guillaumevdn.questcreator.module.condition.type.ConditionPermission;
import com.guillaumevdn.questcreator.module.condition.type.ConditionQuestCompleted;
import com.guillaumevdn.questcreator.module.condition.type.ConditionQuestCompletedTime;
import com.guillaumevdn.questcreator.module.condition.type.ConditionQuestPlayers;
import com.guillaumevdn.questcreator.module.condition.type.ConditionQuestPoints;
import com.guillaumevdn.questcreator.module.condition.type.ConditionQuestWentthroughObject;
import com.guillaumevdn.questcreator.module.condition.type.ConditionScoreboardTag;
import com.guillaumevdn.questcreator.module.condition.type.ConditionScoreboardValue;
import com.guillaumevdn.questcreator.module.condition.type.ConditionTimeOfDay;
import com.guillaumevdn.questcreator.module.condition.type.ConditionVariable;
import com.guillaumevdn.questcreator.module.condition.type.ConditionXpLevel;

public final class ConditionType implements Comparable<ConditionType> {

	// special
	public static final ConditionType DAY_OF_WEEK = registerType("DAY_OF_WEEK", ConditionDayOfWeek.class);
	public static final ConditionType GAME_TIME = registerType("GAME_TIME", ConditionGameTime.class);
	public static final ConditionType ITEMS = registerType("ITEMS", ConditionItems.class);
	public static final ConditionType LOCATION = registerType("LOCATION", ConditionLocation.class);
	public static final ConditionType MONEY = registerType("MONEY", ConditionMoney.class);
	public static final ConditionType PERMISSION = registerType("PERMISSION", ConditionPermission.class);
	public static final ConditionType QUEST_COMPLETED = registerType("QUEST_COMPLETED", ConditionQuestCompleted.class);
	public static final ConditionType QUEST_COMPLETED_TIME = registerType("QUEST_COMPLETED_TIME", ConditionQuestCompletedTime.class);
	public static final ConditionType QUEST_PLAYERS = registerType("QUEST_PLAYERS", ConditionQuestPlayers.class);
	public static final ConditionType QUEST_POINTS = registerType("QUEST_POINTS", ConditionQuestPoints.class);
	public static final ConditionType SCOREBOARD_TAG = registerType("SCOREBOARD_TAG", ConditionScoreboardTag.class);
	public static final ConditionType SCOREBOARD_VALUE = registerType("SCOREBOARD_VALUE", ConditionScoreboardValue.class);
	public static final ConditionType QUEST_WENTTHROUGH_OBJECT = registerType("QUEST_WENTTHROUGH_OBJECT", ConditionQuestWentthroughObject.class);
	public static final ConditionType TIME_OF_DAY = registerType("TIME_OF_DAY", ConditionTimeOfDay.class);
	public static final ConditionType VARIABLE = registerType("VARIABLE", ConditionVariable.class);
	public static final ConditionType XP_LEVEL = registerType("XP_LEVEL", ConditionXpLevel.class);

	// registration
	public static ConditionType registerType(String id, Class<? extends Condition> conditionClass, String... requiredPlugins) {
		return registerType(id, conditionClass, ServerVersion.UNSUPPORTED, ServerVersion.HIGHEST, requiredPlugins);
	}

	public static ConditionType registerType(String id, Class<? extends Condition> conditionClass, ServerVersion minVersion, ServerVersion maxVersion, String... requiredPlugins) {
		id = id.toUpperCase();
		ConditionType type = new ConditionType(id, conditionClass, minVersion, maxVersion, requiredPlugins);
		QuestCreator.inst().getModuleManager().getConditionTypes().put(id, type);
		return type;
	}

	public static ConditionType valueOf(String id) {
		return QuestCreator.inst().getModuleManager().getConditionTypes().get(id.toUpperCase());
	}

	public static List<ConditionType> values() {
		return Utils.asList(QuestCreator.inst().getModuleManager().getConditionTypes().values());
	}

	// base
	private String id;
	private Class<? extends Condition> conditionClass;
	private ServerVersion minVersion, maxVersion;
	private List<String> requiredPlugins;

	private ConditionType(String id, Class<? extends Condition> conditionClass, String... requiredPlugins) {
		this(id, conditionClass, ServerVersion.UNSUPPORTED, ServerVersion.HIGHEST, requiredPlugins);
	}

	private ConditionType(String id, Class<? extends Condition> conditionClass, ServerVersion minVersion, ServerVersion maxVersion, String... requiredPlugins) {
		this.id = id;
		this.conditionClass = conditionClass;
		this.minVersion = minVersion;
		this.maxVersion = maxVersion;
		this.requiredPlugins = requiredPlugins == null ? Utils.emptyList() : Utils.asList(requiredPlugins);
	}

	// get
	public String getId() {
		return id;
	}

	public Class<? extends Condition> getConditionClass() {
		return conditionClass;
	}

	public ServerVersion getMinVersion() {
		return minVersion;
	}

	public ServerVersion getMaxVersion() {
		return maxVersion;
	}

	public List<String> getRequiredPlugins() {
		return requiredPlugins;
	}

	// methods
	/**
	 * Unregister the condition type
	 * @return null
	 */
	public ConditionType unregister() {
		QuestCreator.inst().getModuleManager().getConditionTypes().remove(id.toUpperCase());
		return null;
	}

	public Condition createNew(String id, Parseable parent, ConfigData data, boolean loadOrSave, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		// invalid version
		if (!ServerVersion.CURRENT.isAtLeast(getMinVersion())) {
			data.log("condition type " + getId() + " requires at least server version " + getMinVersion().getName());
			return null;
		}
		if (!ServerVersion.CURRENT.isOrLess(getMaxVersion())) {
			data.log("condition type " + getId() + " supports at max server version " + getMaxVersion().getName());
			return null;
		}
		// invalid plugins
		for (String requiredPlugin : this.getRequiredPlugins()) {
			if (!Utils.isPluginEnabled(requiredPlugin)) {
				data.log("condition type " + getId() + " requires plugin " + requiredPlugin + " to be enabled");
				return null;
			}
		}
		// create
		try {
			// create instance
			Constructor<? extends Condition> constructor = getConditionClass().getConstructor(String.class, Parseable.class, boolean.class, int.class, Mat.class, List.class);
			Condition component = constructor.newInstance(id, parent, mandatory, editorSlot, editorIcon, editorDescription);
			// load or save data
			if (loadOrSave) {
				component.load(data);
			} else {
				component.save(data);
			}
			// return
			return component;
		}
		// couldn't create
		catch (Throwable exception) {
			data.log("unknown error when creating condition " + id + " (" + getConditionClass().getName() + ") with type " + getId());
			exception.printStackTrace();
			return null;
		}
	}

	// overriden methods
	@Override
	public boolean equals(Object obj) {
		return Utils.instanceOf(obj, ConditionType.class) && getId().equalsIgnoreCase(((ConditionType) obj).getId());
	}

	@Override
	public String toString() {
		return getId();
	}

	@Override
	public int compareTo(ConditionType o) {
		return String.CASE_INSENSITIVE_ORDER.compare(getId(), o.getId());
	}

}
