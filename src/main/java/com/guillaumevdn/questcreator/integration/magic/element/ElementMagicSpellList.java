package com.guillaumevdn.questcreator.integration.magic.element;

import java.util.List;

import com.elmakers.mine.bukkit.api.spell.SpellTemplate;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnumList;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.integration.magic.IntegrationInstanceMagic;

/**
 * @author GuillaumeVDN
 */
public class ElementMagicSpellList extends ElementAbstractEnumList<SpellTemplate> {

	public ElementMagicSpellList(Element parent, String id, Need need, Text editorDescription) {
		super(SpellTemplate.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<SpellTemplate> getValues() {
		return CollectionUtils.asList(IntegrationInstanceMagic.controller.getSpellTemplates());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_SWORD;
	}

}
