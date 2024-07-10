package com.guillaumevdn.questcreator.lib.state;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.map.ElementStringMap;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectList;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestState extends ContainerElement {

	private ElementStringMap branches = addStringMap("branches", Need.optional(), TextEditorQC.descriptionQuestStateBranches);
	private ElementStringMap individualBranches = addStringMap("individual_branches", Need.optional(), TextEditorQC.descriptionQuestStateIndividualBranches);
	private ElementStringMap modelVariables = addStringMap("model_variables", Need.optional(), TextEditorQC.descriptionQuestStateModelVariables);
	private ElementQuestObjectList preStateObjects = add(
			new ElementQuestObjectList(true, this, "pre_state_objects", Need.optional(), TextEditorQC.descriptionQuestStatePreStateObjects));
	private ElementQuestObjectList postStateObjects = add(
			new ElementQuestObjectList(true, this, "post_state_objects", Need.optional(), TextEditorQC.descriptionQuestStatePostStateObjects));

	public ElementQuestState(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementStringMap getBranches() {
		return branches;
	}

	public ElementStringMap getIndividualBranches() {
		return individualBranches;
	}

	public ElementStringMap getModelVariables() {
		return modelVariables;
	}

	public ElementQuestObjectList getPreStateObjects() {
		return preStateObjects;
	}

	public ElementQuestObjectList getPostStateObjects() {
		return postStateObjects;
	}

	// ----- methods
	@Override
	public Mat editorIconType() {
		return CommonMats.COMMAND_BLOCK;
	}

}
