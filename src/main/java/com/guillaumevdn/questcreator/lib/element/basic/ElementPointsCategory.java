package com.guillaumevdn.questcreator.lib.element.basic;

import java.util.Comparator;
import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementFakeEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;

/**
 * @author GuillaumeVDN
 */
public class ElementPointsCategory extends ElementFakeEnum<PointsCategory> {

	public ElementPointsCategory(Element parent, String id, Need need, Text editorDescription) {
		super(PointsCategory.class, parent, id, need, editorDescription);
	}

	private static RWWeakHashMap<Object, List<PointsCategory>> cache = new RWWeakHashMap<>(1, 1f);

	@Override
	protected List<PointsCategory> cacheOrBuild() {
		return cachedOrBuild(cache, () -> ConfigQC.pointsCategories.values().stream().sorted(Comparator.comparing(e -> e.getId())));
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.ENDER_CHEST;
	}

}
