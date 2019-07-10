package com.guillaumevdn.questcreator.module.pool.timeframe;

import java.lang.reflect.Constructor;
import java.util.List;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.util.ServerVersion;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.pool.timeframe.time.TimeFrameDaily;
import com.guillaumevdn.questcreator.module.pool.timeframe.time.TimeFrameDayOfWeek;
import com.guillaumevdn.questcreator.module.pool.timeframe.time.TimeFrameFixed;
import com.guillaumevdn.questcreator.module.pool.timeframe.time.TimeFrameMonthly;
import com.guillaumevdn.questcreator.module.pool.timeframe.time.TimeFrameWeekly;

public final class TimeFrameType implements Comparable<TimeFrameType> {

	// special
	public static final TimeFrameType DAILY = registerType("DAILY", TimeFrameDaily.class);
	public static final TimeFrameType DAY_OF_WEEK = registerType("DAY_OF_WEEK", TimeFrameDayOfWeek.class);
	public static final TimeFrameType FIXED = registerType("FIXED", TimeFrameFixed.class);
	public static final TimeFrameType MONTHLY = registerType("MONTHLY", TimeFrameMonthly.class);
	public static final TimeFrameType WEEKLY = registerType("WEEKLY", TimeFrameWeekly.class);

	// registration
	public static TimeFrameType registerType(String id, Class<? extends TimeFrame> timeFrameClass, String... requiredPlugins) {
		return registerType(id, timeFrameClass, ServerVersion.UNSUPPORTED, ServerVersion.HIGHEST, requiredPlugins);
	}

	public static TimeFrameType registerType(String id, Class<? extends TimeFrame> timeFrameClass, ServerVersion minVersion, ServerVersion maxVersion, String... requiredPlugins) {
		id = id.toUpperCase();
		TimeFrameType type = new TimeFrameType(id, timeFrameClass, minVersion, maxVersion, requiredPlugins);
		QuestCreator.inst().getModuleManager().getTimeFrameTypes().put(id, type);
		return type;
	}

	public static TimeFrameType valueOf(String id) {
		return QuestCreator.inst().getModuleManager().getTimeFrameTypes().get(id.toUpperCase());
	}

	public static List<TimeFrameType> values() {
		return Utils.asList(QuestCreator.inst().getModuleManager().getTimeFrameTypes().values());
	}

	// base
	private String id;
	private Class<? extends TimeFrame> timeFrameClass;
	private ServerVersion minVersion, maxVersion;
	private List<String> requiredPlugins;

	private TimeFrameType(String id, Class<? extends TimeFrame> timeFrameClass, String... requiredPlugins) {
		this(id, timeFrameClass, ServerVersion.UNSUPPORTED, ServerVersion.HIGHEST, requiredPlugins);
	}

	private TimeFrameType(String id, Class<? extends TimeFrame> timeFrameClass, ServerVersion minVersion, ServerVersion maxVersion, String... requiredPlugins) {
		this.id = id;
		this.timeFrameClass = timeFrameClass;
		this.minVersion = minVersion;
		this.maxVersion = maxVersion;
		this.requiredPlugins = requiredPlugins == null ? Utils.emptyList() : Utils.asList(requiredPlugins);
	}

	// get
	public String getId() {
		return id;
	}

	public Class<? extends TimeFrame> getTimeFrameClass() {
		return timeFrameClass;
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
	 * Unregister the time frame type
	 * @return null
	 */
	public TimeFrameType unregister() {
		QuestCreator.inst().getModuleManager().getTimeFrameTypes().remove(id.toUpperCase());
		return null;
	}

	public TimeFrame createNew(String id, Parseable parent, ConfigData data, boolean loadOrSave, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		// invalid version
		if (!ServerVersion.CURRENT.isAtLeast(getMinVersion())) {
			data.log("time frame type " + getId() + " requires at least server version " + getMinVersion().getName());
			return null;
		}
		if (!ServerVersion.CURRENT.isOrLess(getMaxVersion())) {
			data.log("time frame type " + getId() + " supports at max server version " + getMaxVersion().getName());
			return null;
		}
		// invalid plugins
		for (String requiredPlugin : this.getRequiredPlugins()) {
			if (!Utils.isPluginEnabled(requiredPlugin)) {
				data.log("time frame type " + getId() + " requires plugin " + requiredPlugin + " to be enabled");
				return null;
			}
		}
		// create
		try {
			// create instance
			Constructor<? extends TimeFrame> constructor = getTimeFrameClass().getConstructor(String.class, Parseable.class, boolean.class, int.class, Mat.class, List.class);
			TimeFrame component = constructor.newInstance(id, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
			data.log("unknown error when creating time frame " + id + " (" + getTimeFrameClass().getName() + ") with type " + getId());
			exception.printStackTrace();
			return null;
		}
	}

	// overriden methods
	@Override
	public boolean equals(Object obj) {
		return Utils.instanceOf(obj, TimeFrameType.class) && getId().equalsIgnoreCase(((TimeFrameType) obj).getId());
	}

	@Override
	public String toString() {
		return getId();
	}

	@Override
	public int compareTo(TimeFrameType o) {
		return String.CASE_INSENSITIVE_ORDER.compare(getId(), o.getId());
	}

}
