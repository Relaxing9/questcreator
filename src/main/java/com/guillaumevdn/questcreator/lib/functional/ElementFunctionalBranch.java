package com.guillaumevdn.questcreator.lib.functional;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public class ElementFunctionalBranch extends ContainerElement {

	private ElementFunctionalQuestObjectList objects = add(
			new ElementFunctionalQuestObjectList(this, "objects", Need.required(), TextEditorQC.descriptionBranchObjects));
	private ElementFunctionalQuestObjectRelativeReference startsAt = add(
			new ElementFunctionalQuestObjectRelativeReference(this, objects, "starts_at", Need.required(), TextEditorQC.descriptionBranchStartsAt));
	private ElementBoolean startsDirectly = addBoolean("starts_directly", Need.optional(true), TextEditorQC.descriptionBranchStartsDirectly);

	public ElementFunctionalBranch(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementFunctionalQuestObjectList getObjects() {
		return objects;
	}

	public ElementFunctionalQuestObjectRelativeReference getStartsAt() {
		return startsAt;
	}

	public ElementBoolean getStartsDirectly() {
		return startsDirectly;
	}

	public ElementFunctionalQuestObject getValidBranchObject(Quest quest, String objectId) {
		ElementFunctionalQuestObject object = objects.getElement(objectId).orNull();
		if (object != null)
			return object;
		throw new IllegalStateException("couldn't find object with id '" + objectId + "' in branch'" + getId() + "' in model '" + quest.getModelId() + "'");
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.PAPER;
	}

}
