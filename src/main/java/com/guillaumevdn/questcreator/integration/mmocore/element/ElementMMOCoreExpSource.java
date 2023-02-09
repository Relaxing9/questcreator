package com.guillaumevdn.questcreator.integration.mmocore.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEnum;
import com.guillaumevdn.gcore.lib.string.Text;

import net.Indyuce.mmocore.experience.EXPSource;

/**
 * @author GuillaumeVDN
 */
public class ElementMMOCoreExpSource extends ElementEnum<EXPSource> {

	public ElementMMOCoreExpSource(Element parent, String id, Need need, Text editorDescription) {
		super(EXPSource.class, parent, id, need, editorDescription);
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.EXPERIENCE_BOTTLE;
	}

}
