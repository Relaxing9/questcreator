package com.guillaumevdn.questcreator.integration.boss.element;

import java.util.List;

import org.mineacademy.boss.api.BossAPI;
import org.mineacademy.boss.model.Boss;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnumList;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementBossList extends ElementAbstractEnumList<Boss> {

	public ElementBossList(Element parent, String id, Need need, Text editorDescription) {
		super(Boss.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<Boss> getValues() {
		return CollectionUtils.asList(BossAPI.getBosses());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.ZOMBIE_HEAD;
	}

}
