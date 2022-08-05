package com.guillaumevdn.questcreator.lib.goto_;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementLinearList;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;

/**
 * @author GuillaumeVDN
 */
public class ElementGotoList extends ElementLinearList<GotoType, Goto> {

	public ElementGotoList(Element parent, String id, Need need, Text editorDescription) {
		super(SerializerQC.GOTO, parent, id, need, editorDescription, CollectionUtils.asList(GotoType.values()));
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.RAIL;
	}

}
