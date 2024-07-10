package com.guillaumevdn.questcreator.lib.object.element;

import java.util.Objects;

import com.guillaumevdn.gcore.lib.element.struct.IElement;
import com.guillaumevdn.gcore.lib.element.struct.SuperElement;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.NodeType;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;

/**
 * @author GuillaumeVDN
 */
public final class QuestObjectNode implements IElement {

	private final NodeType type;
	private final String key;
	private final ElementQuestObject value;
	private final String globalId;
	private final ElementGoto localGoto;

	public QuestObjectNode(String key, String globalId, ElementGoto localGoto) {
		this.type = NodeType.GLOBAL;
		this.key = key;
		this.globalId = globalId;
		this.value = null;
		this.localGoto = localGoto;
	}

	public QuestObjectNode(String key, ElementQuestObject element) {
		this.type = NodeType.LOCAL;
		this.key = key;
		this.globalId = null;
		this.value = element;
		this.localGoto = null;
	}

	// ----- get
	public NodeType getType() {
		return type;
	}

	public String getKey() {
		return key;
	}

	public String getGlobalId() {
		return globalId;
	}

	public ElementQuestObject getActualValue() {
		return value != null ? value : ConfigQC.globalQuestObjects.getElement(globalId).orNull();
	}

	public ElementGoto getActualGoto() {
		return value != null ? value.getGoto() : localGoto;
	}

	public ElementGoto getLocalGoto() {
		return localGoto;
	}

	// ----- abstract element
	@Override
	public String getId() {
		return getKey();
	}

	@Override
	public boolean hasParseableLocations() {
		return getActualValue().hasParseableLocations();
	}

	@Override
	public String getTypeName() {
		return getActualValue().getTypeName();
	}

	@Override
	public String getConfigurationPath() {
		return getActualValue().getConfigurationPath();
	}

	@Override
	public SuperElement getSuperElement() {
		return getActualValue().getSuperElement();
	}

	// ----- object
	@Override
	public int hashCode() {
		return Objects.hash(key);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		QuestObjectNode other = ObjectUtils.castOrNull(obj, getClass());
		return other != null && key.equals(other.key);
	}

}
