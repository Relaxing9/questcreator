package com.guillaumevdn.questcreator.integration.magic.element;

import java.util.List;

import com.elmakers.mine.bukkit.api.wand.WandTemplate;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.integration.magic.IntegrationInstanceMagic;

/**
 * @author GuillaumeVDN
 */
public class ElementMagicWand extends ElementAbstractEnum<WandTemplate> {

	public ElementMagicWand(Element parent, String id, Need need, Text editorDescription) {
		super(WandTemplate.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<WandTemplate> getValues() {
		return CollectionUtils.asList(IntegrationInstanceMagic.controller.getWandTemplates());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.STICK;
	}

}
