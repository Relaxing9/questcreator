package be.pyrrh4.questcreator.model.category.activator;

import java.lang.reflect.Constructor;
import java.util.List;

import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.Creatable;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorAuto;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorBlock;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorDaily;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorDelay;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorDisabled;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorEnabled;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorEntity;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorFirstConnect;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorNPC;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorPreciseEntity;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorWGRegion;


public final class ActivatorType implements Creatable<Activator>, Comparable<ActivatorType> {

	// special
	public static final ActivatorType AUTO = registerType("AUTO", ActivatorAuto.class);
	public static final ActivatorType BLOCK = registerType("BLOCK", ActivatorBlock.class);
	public static final ActivatorType DAILY = registerType("DAILY", ActivatorDaily.class);
	public static final ActivatorType DELAY = registerType("DELAY", ActivatorDelay.class);
	public static final ActivatorType DISABLED = registerType("DISABLED", ActivatorDisabled.class);
	public static final ActivatorType ENABLED = registerType("ENABLED", ActivatorEnabled.class);
	public static final ActivatorType ENTITY = registerType("ENTITY", ActivatorEntity.class);
	public static final ActivatorType FIRST_CONNECT = registerType("FIRST_CONNECT", ActivatorFirstConnect.class);
	public static final ActivatorType NPC = registerType("NPC", ActivatorNPC.class, "Citizens");
	public static final ActivatorType PRECISE_ENTITY = registerType("PRECISE_ENTITY", ActivatorPreciseEntity.class);
	public static final ActivatorType WORLDGUARD_REGION = registerType("WORLDGUARD_REGION", ActivatorWGRegion.class, "WorldGuard");

	// registration
	public static ActivatorType registerType(String id, Class<? extends Activator> conditionClass, String... requiredPlugins) {
		id = id.toUpperCase();
		ActivatorType type = new ActivatorType(id, conditionClass, requiredPlugins);
		QuestCreator.inst().getModelManager().getActivatorTypes().put(id, type);
		return type;
	}

	public static ActivatorType valueOf(String id) {
		return QuestCreator.inst().getModelManager().getActivatorTypes().get(id.toUpperCase());
	}

	public static List<ActivatorType> values() {
		return Utils.asList(QuestCreator.inst().getModelManager().getActivatorTypes().values());
	}

	// base
	private String id;
	private Class<? extends Activator> conditionClass;
	private boolean canTakeAfterCompletion;
	private List<String> requiredPlugins;

	private ActivatorType(String id, Class<? extends Activator> conditionClass, String... requiredPlugins) {
		this.id = id;
		this.conditionClass = conditionClass;
		this.requiredPlugins = requiredPlugins == null ? Utils.emptyList() : Utils.asList(requiredPlugins);
	}

	// overriden methods
	@Override
	public boolean equals(Object obj) {
		return Utils.instanceOf(obj, ActivatorType.class) && getId().equalsIgnoreCase(((ActivatorType) obj).getId());
	}

	@Override
	public String toString() {
		return getId();
	}

	@Override
	public int compareTo(ActivatorType o) {
		return String.CASE_INSENSITIVE_ORDER.compare(getId(), o.getId());
	}

	// get
	public String getId() {
		return id;
	}

	public Class<? extends Activator> getActivatorClass() {
		return conditionClass;
	}

	public boolean canTakeAfterCompletion() {
		return canTakeAfterCompletion;
	}

	public List<String> getRequiredPlugins() {
		return requiredPlugins;
	}

	// methods
	/**
	 * Unregister the condition type
	 * @return null
	 */
	public ActivatorType unregister() {
		QuestCreator.inst().getModelManager().getActivatorTypes().remove(id.toUpperCase());
		return null;
	}

	@Override
	public LoadResult<Activator> createNew(Loadable<?> parent, String id) {
		return createNew(parent, id, null, null, null);
	}

	@Override
	public LoadResult<Activator> createNew(Loadable<?> parent, String id, YMLConfiguration config, String configPath, String configErrorPrefix) {
		// invalid plugins
		for (String requiredPlugin : this.getRequiredPlugins()) {
			if (!Utils.isPluginEnabled(requiredPlugin)) {
				return new LoadResult<Activator>(parent.loadResult().getConfigErrorPrefix(), new ActivatorDisabled(parent, id), "activator type '" + this.getId() + "' requires plugin '" + requiredPlugin + "' to be enabled", true);
			}
		}
		// initialize
		try {
			// create instance
			Constructor<? extends Activator> constructor = this.getActivatorClass().getConstructor(Loadable.class, String.class);
			Activator activator = constructor.newInstance(parent, id);
			activator.loadResult().setConfigErrorPrefix(configErrorPrefix);
			// load settings
			if (config != null && configPath != null) {
				activator.loadSettings(config, configPath);
			}
			// return
			return activator.loadResult();
		}
		// couldn't initialize
		catch (Throwable exception) {
			exception.printStackTrace();
			return new LoadResult<Activator>(parent.loadResult().getConfigErrorPrefix(), new ActivatorDisabled(parent, id), "an unknown error occured while trying to instanciate activator " + this.getActivatorClass().getSimpleName(), true);
		}
	}

}
