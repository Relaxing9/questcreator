package com.guillaumevdn.questcreator.lib.quest.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.map.ElementEnumMap;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectList;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestEndTypeObjectListCollection extends ElementEnumMap<QuestEndType, ElementQuestObjectList> {

	public ElementQuestEndTypeObjectListCollection(Element parent, String id, Need need, Text editorDescription) {
		super(QuestEndType.class, parent, id, need, editorDescription, map -> {
			for (QuestEndType type : QuestEndType.values()) {
				map.put(type, type.getIcon());
			}
		});
	}

	// ----- add
	@Override
	public ElementQuestObjectList createElement(String elementId) {
		return new ElementQuestObjectList(true, this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.HOPPER;
	}

}
