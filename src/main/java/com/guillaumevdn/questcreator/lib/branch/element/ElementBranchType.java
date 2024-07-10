package com.guillaumevdn.questcreator.lib.branch.element;

import java.util.Comparator;
import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.branch.BranchType;
import com.guillaumevdn.questcreator.lib.branch.BranchTypes;

/**
 * @author GuillaumeVDN
 */
public final class ElementBranchType extends ElementTypableElementType<BranchType> {

	public ElementBranchType(Element parent, String id, Text editorDescription) {
		super(BranchTypes.inst(), parent, id, editorDescription);
	}

	private static RWWeakHashMap<Object, List<BranchType>> cache = new RWWeakHashMap<>(1, 1f);

	@Override
	protected List<BranchType> cacheOrBuild() {
		return cachedOrBuild(cache, () -> BranchTypes.inst().values().stream().sorted(Comparator.comparing(e -> e.getId())));
	}

	@Override
	public Mat editorIconType() {
		return parseGeneric().ifPresentMap(BranchType::getIcon).orElse(CommonMats.REDSTONE);
	}

}
