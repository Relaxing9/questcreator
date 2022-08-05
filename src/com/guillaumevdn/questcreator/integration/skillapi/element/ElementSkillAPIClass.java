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
import com.sucy.skill.api.classes.RPGClass;

/**
 * @author GuillaumeVDN
 */
public class ElementSkillAPIClass extends ElementAbstractEnum<RPGClass> {

	public ElementSkillAPIClass(Element parent, String id, Need need, Text editorDescription) {
		super(RPGClass.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<RPGClass> getValues() {
		return CollectionUtils.asList(SkillAPI.getClasses().values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_SWORD;
	}

}
