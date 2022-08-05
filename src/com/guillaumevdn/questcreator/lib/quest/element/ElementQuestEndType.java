package com.guillaumevdn.questcreator.lib.quest.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestEndType extends ElementEnum<QuestEndType> {

	public ElementQuestEndType(Element parent, String id, Need need, Text editorDescription) {
		super(QuestEndType.class, parent, id, need, editorDescription);
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.REPEATER;
	}

}
