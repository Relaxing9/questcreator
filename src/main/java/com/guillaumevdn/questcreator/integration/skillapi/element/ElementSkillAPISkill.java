package com.guillaumevdn.questcreator.integration.skillapi.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.skills.Skill;

/**
 * @author GuillaumeVDN
 */
public class ElementSkillAPISkill extends ElementAbstractEnum<Skill> {

	public ElementSkillAPISkill(Element parent, String id, Need need, Text editorDescription) {
		super(Skill.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<Skill> getValues() {
		return CollectionUtils.asList(SkillAPI.getSkills().values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.BLAZE_ROD;
	}

}
