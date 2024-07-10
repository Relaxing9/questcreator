package com.guillaumevdn.questcreator.lib.functional;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementFunctionalQuestObjectRelativeReference extends ElementAbstractEnum<ElementFunctionalQuestObject> {

	private final ElementFunctionalQuestObjectList listRef;

	public ElementFunctionalQuestObjectRelativeReference(Element parent, ElementFunctionalQuestObjectList listRef, String id, Need need,
			Text editorDescription) {
		super(Serializer.of(ElementFunctionalQuestObject.class, object -> object.getId(), string -> {
			return listRef.getValue(string).orNull();
		}, false), false, parent, id, need, editorDescription);
		this.listRef = listRef;
	}

	// ----- get
	public ElementFunctionalQuestObjectList getListRef() {
		return listRef;
	}

	@Override
	public List<ElementFunctionalQuestObject> getValues() {
		return CollectionUtils.asList(listRef.values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
