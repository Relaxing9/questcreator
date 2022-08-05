package com.guillaumevdn.questcreator.lib.object.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnumList;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestObjectRelativeReferenceList extends ElementAbstractEnumList<QuestObjectNode> {

	private final ElementQuestObjectList listRef;

	public ElementQuestObjectRelativeReferenceList(Element parent, ElementQuestObjectList listRef, String id, Need need, Text editorDescription) {
		super(Serializer.of(QuestObjectNode.class, object -> object.getId(), string -> {
			return listRef.getElement(string).orNull();
		}, false), false, parent, id, need, editorDescription);
		this.listRef = listRef;
	}

	// ----- get
	public ElementQuestObjectList getListRef() {
		return listRef;
	}

	@Override
	public List<QuestObjectNode> getValues() {
		return CollectionUtils.asList(listRef.values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
