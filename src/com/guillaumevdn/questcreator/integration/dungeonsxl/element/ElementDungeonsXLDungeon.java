package com.guillaumevdn.questcreator.integration.dungeonsxl.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;

import de.erethon.dungeonsxl.DungeonsXL;
import de.erethon.dungeonsxl.api.dungeon.Dungeon;

/**
 * @author GuillaumeVDN
 */
public class ElementDungeonsXLDungeon extends ElementAbstractEnum<Dungeon> {

	public ElementDungeonsXLDungeon(Element parent, String id, Need need, Text editorDescription) {
		super(Dungeon.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<Dungeon> getValues() {
		return CollectionUtils.asList(DungeonsXL.getInstance().getDungeonRegistry().getAll());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_SWORD;
	}

}
