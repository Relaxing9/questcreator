package com.guillaumevdn.questcreator.lib.object.type;

import java.util.List;

import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;

/**
 * @author GuillaumeVDN
 */
public interface QuestObjectTypeDelegate {

	default List<ElementQuestObject> parseDelegates(ElementQuestObject object) {
		return parseDelegates(object, Replacer.GENERIC);
	}

	List<ElementQuestObject> parseDelegates(ElementQuestObject object, Replacer replacer);

	default Optional<Boolean> parseOrderedDelegates(ElementQuestObject object) {
		return parseOrderedDelegates(object, Replacer.GENERIC);
	}

	Optional<Boolean> parseOrderedDelegates(ElementQuestObject object, Replacer replacer);

	default Optional<Integer> parseRequiredDelegates(ElementQuestObject object) {
		return parseRequiredDelegates(object, Replacer.GENERIC);
	}

	Optional<Integer> parseRequiredDelegates(ElementQuestObject object, Replacer replacer);

}
