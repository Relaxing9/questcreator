package com.guillaumevdn.questcreator.lib.object.element;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranchReference;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestObjectReference extends ElementAbstractEnum<QuestObjectNode> {

	private final ElementBranchReference branch;

	public ElementQuestObjectReference(Element parent, ElementBranchReference branch, String id, Need need, Text editorDescription) {
		super(Serializer.of(QuestObjectNode.class, object -> object.getKey(), string -> {
			ElementBranch b = branch.parseGeneric().orNull();
			return b == null ? null : b.getObjects().getElement(string).orNull();
		}, false), false, parent, id, need, editorDescription);
		this.branch = branch;
	}

	// ----- get
	public ElementBranchReference getModel() {
		return branch;
	}

	@Override
	public List<QuestObjectNode> getValues() {
		ElementBranch b = branch.parseGeneric().orNull();
		return b == null ? new ArrayList<>() : CollectionUtils.asList(b.getObjects().values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
