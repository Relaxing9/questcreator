package com.guillaumevdn.questcreator.integration;

import java.util.HashMap;
import java.util.Map;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.integration.IntegrationInstance;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.reflection.Reflection;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.ConditionTypes;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectType;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceQC extends IntegrationInstance {

	private Map<String, Class<? extends QuestObjectType>> objects = new HashMap<>(0);
	private Map<String, Class<? extends ConditionType>> conditions = new HashMap<>(0);

	public IntegrationInstanceQC(Integration integration) {
		super(integration);
	}

	// ----- set
	public <T extends QuestObjectType> void registerObjectType(String id, Class<T> typeClass) {
		objects.put(id, typeClass);
	}

	public <T extends ConditionType> void registerConditionType(String id, Class<T> typeClass) {
		conditions.put(id, typeClass);
	}

	// ----- activation
	@Override
	public boolean activate() {
		objects.forEach((id, typeClass) -> {
			try {
				QuestObjectType type = Reflection.newInstance(typeClass, id).get();
				QuestObjectTypes.inst().register(type);
				QuestObjectTypeEvent typeEvent = ObjectUtils.castOrNull(type, QuestObjectTypeEvent.class);
				if (typeEvent != null && typeEvent.getEvent() != null) {
					typeEvent.getEvent().registerListener();
				}
			} catch (Throwable exception) {
				QuestCreator.inst().getMainLogger().error("Couldn't register integration object " + id + " (" + typeClass.getSimpleName() + ")", exception);
			}
		});
		conditions.forEach((id, typeClass) -> {
			try {
				ConditionTypes.inst().register(Reflection.newInstance(typeClass, id).get());
			} catch (Throwable exception) {
				QuestCreator.inst().getMainLogger().error("Couldn't register integration condition " + id + " (" + typeClass.getSimpleName() + ")", exception);
			}
		});
		return true;
	}

	@Override
	public void deactivate() {
		objects.keySet().forEach(id -> {
			QuestObjectType type = QuestObjectTypes.inst().safeValueOf(id);
			if (type != null) {
				QuestObjectTypes.inst().unregister(type);
				QuestObjectTypeEvent typeEvent = ObjectUtils.castOrNull(type, QuestObjectTypeEvent.class);
				if (typeEvent != null && typeEvent.getEvent() != null) {
					typeEvent.getEvent().unregisterListener();
				}
			}
		});
		conditions.keySet().forEach(id -> {
			ConditionType type = ConditionTypes.inst().safeValueOf(id);
			if (type != null) {
				ConditionTypes.inst().unregister(type);
			}
		});
	}

}
