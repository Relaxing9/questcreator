package com.guillaumevdn.questcreator.integration.holographicdisplays.element;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.map.ElementAbstractEnumMap;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestStatusHologramCollection extends ElementAbstractEnumMap<QuestStatus, ElementHolographicDisplaysHologram> {

	private boolean allowExpiration;

	public ElementQuestStatusHologramCollection(Element parent, String id, Need need, boolean allowExpiration, Text editorDescription) {
		super(QuestStatus.class, parent, id, need, editorDescription, CollectionUtils.asList(QuestStatus.values()));
		this.allowExpiration = allowExpiration;
	}

	// ----- add
	@Override
	public ElementHolographicDisplaysHologram createElement(String elementId) {
		return new ElementHolographicDisplaysHologram(this, elementId, Need.optional(), allowExpiration, null);
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.PAPER;
	}

}
