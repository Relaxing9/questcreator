package com.guillaumevdn.questcreator.lib.object.element;

import java.util.Comparator;
import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectType;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;

/**
 * @author GuillaumeVDN
 */
public final class ElementQuestObjectType extends ElementTypableElementType<QuestObjectType> {

	public ElementQuestObjectType(Element parent, String id, Text editorDescription) {
		super(QuestObjectTypes.inst(), parent, id, editorDescription);
	}

	private static RWWeakHashMap<Object, List<QuestObjectType>> cache = new RWWeakHashMap<>(1, 1f);

	@Override
	protected List<QuestObjectType> cacheOrBuild() {
		return cachedOrBuild(cache, () -> QuestObjectTypes.inst().values().stream().sorted(Comparator.comparing(e -> e.getId())));
	}

	@Override
	public Mat editorIconType() {
		return parseGeneric().ifPresentMap(QuestObjectType::getIcon).orElse(CommonMats.REDSTONE);
	}

}
