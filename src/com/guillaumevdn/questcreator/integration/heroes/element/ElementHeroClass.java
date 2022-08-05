package com.guillaumevdn.questcreator.integration.heroes.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.classes.HeroClass;

/**
 * @author GuillaumeVDN
 */
public class ElementHeroClass extends ElementAbstractEnum<HeroClass> {

	public ElementHeroClass(Element parent, String id, Need need, Text editorDescription) {
		super(HeroClass.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<HeroClass> getValues() {
		return CollectionUtils.asList(Heroes.getInstance().getClassManager().getClasses());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_SWORD;
	}

}
