package com.guillaumevdn.questcreator.lib.element.map;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.element.type.map.ElementEnumMap;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestEndTypeNotifyMap extends ElementEnumMap<QuestEndType, ElementNotify> {

	public ElementQuestEndTypeNotifyMap(Element parent, String id, Need need, Text editorDescription) {
		super(QuestEndType.class, parent, id, need, editorDescription, map -> {
			for (QuestEndType state : QuestEndType.values()) {
				map.put(state, state.getIcon());
			}
		});
	}

	// ----- add
	@Override
	public ElementNotify createElement(String elementId) {
		return new ElementNotify(this, elementId, Need.optional(), null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.GOLDEN_APPLE;
	}

}
