package com.guillaumevdn.questcreator.module.activator;

import java.lang.reflect.Constructor;
import java.util.List;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorAuto;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorBlock;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorCitizensNPC;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorDaily;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorDelay;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorDisabled;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorEnabled;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorEntity;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorFirstConnect;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorPreciseEntity;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorWGRegion;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.data.CompactDataLink;
import com.guillaumevdn.gcore.lib.parseable.data.DataLink;
import com.guillaumevdn.gcore.lib.parseable.data.RegularDataLink;
import com.guillaumevdn.gcore.lib.util.Utils;

public final class ActivatorType implements Comparable<ActivatorType> {

	// special
	public static final ActivatorType AUTO = registerType("AUTO", ActivatorAuto.class);
	public static final ActivatorType BLOCK = registerType("BLOCK", ActivatorBlock.class);
	public static final ActivatorType DAILY = registerType("DAILY", ActivatorDaily.class);
	public static final ActivatorType DELAY = registerType("DELAY", ActivatorDelay.class);
	public static final ActivatorType DISABLED = registerType("DISABLED", ActivatorDisabled.class);
	public static final ActivatorType ENABLED = registerType("ENABLED", ActivatorEnabled.class);
	public static final ActivatorType ENTITY = registerType("ENTITY", ActivatorEntity.class);
	public static final ActivatorType FIRST_CONNECT = registerType("FIRST_CONNECT", ActivatorFirstConnect.class);
	public static final ActivatorType NPC = registerType("NPC", ActivatorCitizensNPC.class, "Citizens");
	public static final ActivatorType PRECISE_ENTITY = registerType("PRECISE_ENTITY", ActivatorPreciseEntity.class);
	public static final ActivatorType WORLDGUARD_REGION = registerType("WORLDGUARD_REGION", ActivatorWGRegion.class, "WorldGuard");

	// registration
	public static ActivatorType registerType(String id, Class<? extends Activator> activatorClass, String... requiredPlugins) {
		id = id.toUpperCase();
		ActivatorType type = new ActivatorType(id, activatorClass, requiredPlugins);
		QuestCreator.inst().getModuleManager().getActivatorTypes().put(id, type);
		return type;
	}

	public static ActivatorType valueOf(String id) {
		return QuestCreator.inst().getModuleManager().getActivatorTypes().get(id.toUpperCase());
	}

	public static List<ActivatorType> values() {
		return Utils.asList(QuestCreator.inst().getModuleManager().getActivatorTypes().values());
	}

	// base
	private String id;
	private Class<? extends Activator> activatorClass;
	private boolean canTakeAfterCompletion;
	private List<String> requiredPlugins;

	private ActivatorType(String id, Class<? extends Activator> activatorClass, String... requiredPlugins) {
		this.id = id;
		this.activatorClass = activatorClass;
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
		return activatorClass;
	}

	public boolean canTakeAfterCompletion() {
		return canTakeAfterCompletion;
	}

	public List<String> getRequiredPlugins() {
		return requiredPlugins;
	}

	// methods
	/**
	 * Unregister the activator type
	 * @return null
	 */
	public ActivatorType unregister() {
		QuestCreator.inst().getModuleManager().getActivatorTypes().remove(id.toUpperCase());
		return null;
	}

	public Activator createNew(String id, Parseable parent, DataLink data, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		// invalid plugins
		for (String requiredPlugin : this.getRequiredPlugins()) {
			if (!Utils.isPluginEnabled(requiredPlugin)) {
				data.log("activator type " + getId() + " requires plugin " + requiredPlugin + " to be enabled");
				return null;
			}
		}
		// create
		try {
			// create instance
			Constructor<? extends Activator> constructor = getActivatorClass().getConstructor(String.class, Parseable.class, boolean.class, int.class, Mat.class, List.class);
			Activator component = constructor.newInstance(id, parent, mandatory, editorSlot, editorIcon, editorDescription);
			// load data
			data.setComponent(component);
			component.setLastData(data);
			if (data instanceof CompactDataLink) {
				CompactDataLink compact = (CompactDataLink) data;
				if (compact.getParameters() != null) {
					component.load(compact);
				}
			} else if (data instanceof RegularDataLink) {
				RegularDataLink regular = (RegularDataLink) data;
				if (regular.getConfig() != null) {
					component.load(regular);
				}
			}
			// return
			return component;
		}
		// couldn't create
		catch (Throwable exception) {
			data.log("unknown error when creating activator " + id + " (" + getActivatorClass().getName() + ") with type " + getId());
			exception.printStackTrace();
			return null;
		}
	}

}
