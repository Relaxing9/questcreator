package com.guillaumevdn.questcreator.lib.element.basic;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.gui.element.item.type.quests.LocationsMode;

/**
 * @author GuillaumeVDN
 */
public class ElementLocationsMode extends ElementEnum<LocationsMode> {

	public ElementLocationsMode(Element parent, String id, Need need, Text editorDescription) {
		super(LocationsMode.class, parent, id, need, editorDescription);
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.APPLE;
	}

}
