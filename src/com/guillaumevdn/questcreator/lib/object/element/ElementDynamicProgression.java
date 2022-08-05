package com.guillaumevdn.questcreator.lib.object.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class ElementDynamicProgression extends ContainerElement {

	private ElementString partId = addString("part_id", Need.optional("default"), TextEditorQC.descriptionQuestObjectItemsDynamicProgressionPartId);
	private ElementString current = addString("current", Need.optional(), TextEditorQC.descriptionQuestObjectItemsDynamicProgressionCurrent);
	private ElementString goal = addString("goal", Need.optional(), TextEditorQC.descriptionQuestObjectItemsDynamicProgressionGoal);

	public ElementDynamicProgression(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	public ElementString getPartId() {
		return partId;
	}

	public ElementString getCurrent() {
		return current;
	}

	public ElementString getGoal() {
		return goal;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.COMMAND_BLOCK;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> desc = CollectionUtils.asList(getPartId().getRawValueOrDefault());
		if (current.readContains()) {
			desc.add("current : " + current.getRawValue());
		}
		if (goal.readContains()) {
			desc.add("current : " + goal.getRawValue());
		}
		return desc;
	}

}
