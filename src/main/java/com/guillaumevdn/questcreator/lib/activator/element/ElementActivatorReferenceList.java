package com.guillaumevdn.questcreator.lib.activator.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnumList;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;

/**
 * @author GuillaumeVDN
 */
public class ElementActivatorReferenceList extends ElementAbstractEnumList<ElementActivator> {

	public ElementActivatorReferenceList(Element parent, String id, Need need, Text editorDescription) {
		super(SerializerQC.ACTIVATOR, false, parent, id, need, editorDescription);
	}

	// ----- get
	@Override
	public List<ElementActivator> getValues() {
		return CollectionUtils.asList(ConfigQC.activators.values());
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.REDSTONE;
	}

}
