package com.guillaumevdn.questcreator.lib.pool;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEnum;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementPoolAmountTolerance extends ElementEnum<PoolAmountTolerance> {

	public ElementPoolAmountTolerance(Element parent, String id, Need need, Text editorDescription) {
		super(PoolAmountTolerance.class, parent, id, need, editorDescription);
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.HOPPER;
	}

}
