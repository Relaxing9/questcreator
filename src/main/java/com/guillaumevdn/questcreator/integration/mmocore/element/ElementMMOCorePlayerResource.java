package com.guillaumevdn.questcreator.integration.mmocore.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEnum;
import com.guillaumevdn.gcore.lib.string.Text;

import net.Indyuce.mmocore.api.player.profess.resource.PlayerResource;

/**
 * @author GuillaumeVDN
 */
public class ElementMMOCorePlayerResource extends ElementEnum<PlayerResource> {

	public ElementMMOCorePlayerResource(Element parent, String id, Need need, Text editorDescription) {
		super(PlayerResource.class, parent, id, need, editorDescription);
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.EXPERIENCE_BOTTLE;
	}

}
