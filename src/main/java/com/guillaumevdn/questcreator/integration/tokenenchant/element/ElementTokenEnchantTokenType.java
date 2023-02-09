package com.guillaumevdn.questcreator.integration.tokenenchant.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.vk2gpz.tokenenchant.api.TokenHandlerType;

/**
 * @author GuillaumeVDN
 */
public class ElementTokenEnchantTokenType extends ElementEnum<TokenHandlerType> {

	public ElementTokenEnchantTokenType(Element parent, String id, Need need, Text editorDescription) {
		super(TokenHandlerType.class, parent, id, need, editorDescription);
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.EXPERIENCE_BOTTLE;
	}

}
