package com.guillaumevdn.questcreator.lib.activator.element;

import java.util.Comparator;
import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.activator.ActivatorType;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;

/**
 * @author GuillaumeVDN
 */
public final class ElementActivatorType extends ElementTypableElementType<ActivatorType> {

	public ElementActivatorType(Element parent, String id, Text editorDescription) {
		super(ActivatorTypes.inst(), parent, id, editorDescription);
	}

	private static RWWeakHashMap<Object, List<ActivatorType>> cache = new RWWeakHashMap<>(1, 1f);

	@Override
	protected List<ActivatorType> cacheOrBuild() {
		return cachedOrBuild(cache, () -> ActivatorTypes.inst().values().stream().sorted(Comparator.comparing(e -> e.getId())));
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.REDSTONE;
	}

}
