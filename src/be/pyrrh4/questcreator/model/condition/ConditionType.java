package be.pyrrh4.questcreator.model.condition;

import java.lang.reflect.Constructor;
import java.util.List;

import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.Creatable;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.util.ServerVersion;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.type.ConditionItem;
import be.pyrrh4.questcreator.model.condition.type.ConditionMoney;
import be.pyrrh4.questcreator.model.condition.type.ConditionPermission;
import be.pyrrh4.questcreator.model.condition.type.ConditionQuestCompleted;
import be.pyrrh4.questcreator.model.condition.type.ConditionQuestCompletedTime;
import be.pyrrh4.questcreator.model.condition.type.ConditionQuestWentthroughObject;
import be.pyrrh4.questcreator.model.condition.type.ConditionVariable;
import be.pyrrh4.questcreator.model.condition.type.ConditionXpLevel;


public final class ConditionType implements Creatable<Condition>, Comparable<ConditionType> {

	// special
	public static final ConditionType ITEM = registerType("ITEM", ConditionItem.class, true);
	public static final ConditionType MONEY = registerType("MONEY", ConditionMoney.class, true);
	public static final ConditionType PERMISSION = registerType("PERMISSION", ConditionPermission.class, false);
	public static final ConditionType QUEST_COMPLETED = registerType("QUEST_COMPLETED", ConditionQuestCompleted.class, true);
	public static final ConditionType QUEST_COMPLETED_TIME = registerType("QUEST_COMPLETED_TIME", ConditionQuestCompletedTime.class, true);
	public static final ConditionType QUEST_WENTTHROUGH_OBJECT = registerType("QUEST_WENTTHROUGH_OBJECT", ConditionQuestWentthroughObject.class, false);
	public static final ConditionType VARIABLE = registerType("VARIABLE", ConditionVariable.class, false);
	public static final ConditionType XP_LEVEL = registerType("XP_LEVEL", ConditionXpLevel.class, true);

	// registration
	public static ConditionType registerType(String id, Class<? extends Condition> conditionClass, boolean canTakeAfterCompletion, String... requiredPlugins) {
		return registerType(id, conditionClass, canTakeAfterCompletion, ServerVersion.UNSUPPORTED, requiredPlugins);
	}

	public static ConditionType registerType(String id, Class<? extends Condition> conditionClass, boolean canTakeAfterCompletion, ServerVersion requiredVersion, String... requiredPlugins) {
		id = id.toUpperCase();
		ConditionType type = new ConditionType(id, conditionClass, canTakeAfterCompletion, requiredVersion, requiredPlugins);
		QuestCreator.inst().getModelManager().getConditionTypes().put(id, type);
		return type;
	}

	public static ConditionType valueOf(String id) {
		return QuestCreator.inst().getModelManager().getConditionTypes().get(id.toUpperCase());
	}

	public static List<ConditionType> values() {
		return Utils.asList(QuestCreator.inst().getModelManager().getConditionTypes().values());
	}

	// base
	private String id;
	private Class<? extends Condition> conditionClass;
	private boolean canTakeAfterCompletion;
	private ServerVersion requiredVersion;
	private List<String> requiredPlugins;

	private ConditionType(String id, Class<? extends Condition> conditionClass, boolean canTakeAfterCompletion, String... requiredPlugins) {
		this(id, conditionClass, canTakeAfterCompletion, ServerVersion.UNSUPPORTED, requiredPlugins);
	}

	private ConditionType(String id, Class<? extends Condition> conditionClass, boolean canTakeAfterCompletion, ServerVersion requiredVersion, String... requiredPlugins) {
		this.id = id;
		this.conditionClass = conditionClass;
		this.canTakeAfterCompletion = canTakeAfterCompletion;
		this.requiredVersion = requiredVersion;
		this.requiredPlugins = requiredPlugins == null ? Utils.emptyList() : Utils.asList(requiredPlugins);
	}

	// get
	public String getId() {
		return id;
	}

	public Class<? extends Condition> getConditionClass() {
		return conditionClass;
	}

	public boolean canTakeAfterCompletion() {
		return canTakeAfterCompletion;
	}

	public ServerVersion getRequiredVersion() {
		return requiredVersion;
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
		QuestCreator.inst().getModelManager().getConditionTypes().remove(id.toUpperCase());
		return null;
	}

	@Override
	public LoadResult<Condition> createNew(Loadable<?> parent, String id) {
		return createNew(parent, id, null, null, null);
	}

	@Override
	public LoadResult<Condition> createNew(Loadable<?> parent, String id, YMLConfiguration config, String configPath, String configErrorPrefix) {
		// invalid version
		if (ServerVersion.CURRENT.isLessThan(this.getRequiredVersion())) {
			return new LoadResult<Condition>(parent.loadResult().getConfigErrorPrefix(), new ConditionMoney(parent, id), "condition type '" + this.getId() + "' required at least server version " + this.getRequiredVersion().getName() + " (this server is running " + ServerVersion.CURRENT.getName() + ")", true);
		}

		// invalid plugins
		for (String requiredPlugin : this.getRequiredPlugins()) {
			if (!Utils.isPluginEnabled(requiredPlugin)) {
				return new LoadResult<Condition>(parent.loadResult().getConfigErrorPrefix(), new ConditionMoney(parent, id), "condition type '" + this.getId() + "' required plugin " + requiredPlugin + " to be fully enabled", true);
			}
		}

		// initialize condition
		try {
			// create instance
			Constructor<? extends Condition> constructor = this.getConditionClass().getConstructor(Loadable.class, String.class);
			Condition condition = constructor.newInstance(parent, id);
			condition.loadResult().setConfigErrorPrefix(configErrorPrefix);
			// load settings if from config
			if (config != null && configPath != null) {
				condition.loadSettings(config, configPath);
			}
			// return
			return condition.loadResult();
		}
		// couldn't initialize
		catch (Throwable exception) {
			exception.printStackTrace();
			return new LoadResult<Condition>(parent.loadResult().getConfigErrorPrefix(), new ConditionMoney(parent, id), "an unknown error occured while trying to instanciate condition " + this.getConditionClass().getSimpleName(), true);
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
