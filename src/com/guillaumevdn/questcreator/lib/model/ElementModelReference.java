package com.guillaumevdn.questcreator.lib.model;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;

/**
 * @author GuillaumeVDN
 */
public class ElementModelReference extends ElementAbstractEnum<ElementModel> {

	public ElementModelReference(Element parent, String id, Need need, Text editorDescription) {
		super(SerializerQC.MODEL, false, parent, id, need, editorDescription);
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

	@Override
	public List<ElementModel> getValues() {
		return CollectionUtils.asList(ConfigQC.models.values());
	}

}
