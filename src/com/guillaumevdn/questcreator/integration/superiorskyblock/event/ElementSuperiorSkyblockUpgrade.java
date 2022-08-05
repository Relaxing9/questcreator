package com.guillaumevdn.questcreator.integration.superiorskyblock.event;

import java.util.List;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.upgrades.Upgrade;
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
public class ElementSuperiorSkyblockUpgrade extends ElementAbstractEnum<Upgrade> {

	public ElementSuperiorSkyblockUpgrade(Element parent, String id, Need need, Text editorDescription) {
		super(Upgrade.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<Upgrade> getValues() {
		return CollectionUtils.asList(SuperiorSkyblockAPI.getUpgrades().getUpgrades());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
