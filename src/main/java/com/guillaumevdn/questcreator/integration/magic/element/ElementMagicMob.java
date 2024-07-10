package com.guillaumevdn.questcreator.integration.magic.element;

import java.util.List;
import java.util.stream.Collectors;

import com.elmakers.mine.bukkit.api.entity.EntityData;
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
public class ElementMagicMob extends ElementAbstractEnum<EntityData> {

	public ElementMagicMob(Element parent, String id, Need need, Text editorDescription) {
		super(EntityData.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<EntityData> getValues() {
		return CollectionUtils.asList(IntegrationInstanceMagic.controller.getMobKeys().stream().map(key -> IntegrationInstanceMagic.controller.getMob(key))
				.collect(Collectors.toList()));
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_SWORD;
	}

}
