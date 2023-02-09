package com.guillaumevdn.questcreator.integration.mmocore.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;

import net.Indyuce.mmocore.MMOCore;
import net.Indyuce.mmocore.api.player.profess.PlayerClass;

/**
 * @author GuillaumeVDN
 */
public class ElementMMOCoreClass extends ElementAbstractEnum<PlayerClass> {

	public ElementMMOCoreClass(Element parent, String id, Need need, Text editorDescription) {
		super(PlayerClass.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<PlayerClass> getValues() {
		return CollectionUtils.asList(MMOCore.plugin.classManager.getAll());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.BLAZE_ROD;
	}

}
