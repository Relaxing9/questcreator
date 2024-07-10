package com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectList;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectRelativeReference;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;

/**
 * @author GuillaumeVDN
 */
public class ElementDivergenceObjects extends ContainerElement {

	private ElementQuestObjectRelativeReference object = add(new ElementQuestObjectRelativeReference(this,
			(ElementQuestObjectList) getParent().getParent().getParent(), "object", Need.required(), TextEditorQC.descriptionDivergenceObjectsObject));
	private ElementConditions conditions = add(new ElementConditions(this, "conditions", Need.optional(), TextEditorQC.descriptionDivergenceObjectsConditions));
	private ElementGoto goto_ = add(new ElementGoto(this, "goto", Need.required(), TextEditorQC.descriptionDivergenceObjectsGoto));

	public ElementDivergenceObjects(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementQuestObjectRelativeReference getObject() {
		return object;
	}

	public ElementConditions getConditions() {
		return conditions;
	}

	public ElementGoto getGoto() {
		return goto_;
	}

	// ----- editor
	@Override
	public List<String> editorCurrentValue() {
		List<String> result = CollectionUtils.asList(object.parseGeneric().ifPresentMap(QuestObjectNode::getId).orElse("/"));
		if (conditions.getConditions().size() != 0) {
			result.add(StringUtils.pluralizeAmountDesc("condition", conditions.getConditions().size()));
		}
		goto_.parseGeneric().ifPresentDo(goto_ -> result.add("goto " + goto_.getType().name() + " " + StringUtils.toTextString(" ", goto_.getArguments())));
		return result;
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.HOPPER;
	}

}
