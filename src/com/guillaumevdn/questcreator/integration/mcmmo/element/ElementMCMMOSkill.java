package com.guillaumevdn.questcreator.integration.mcmmo.element;

import java.util.List;

import com.gmail.nossr50.datatypes.skills.SkillType;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementMCMMOSkill extends ElementAbstractEnum<SkillType> {

	public ElementMCMMOSkill(Element parent, String id, Need need, Text editorDescription) {
		super(SkillType.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<SkillType> getValues() {
		return CollectionUtils.asList(SkillType.values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_SWORD;
	}

}
