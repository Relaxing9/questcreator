package com.guillaumevdn.questcreator.lib.branch.element;

import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.branch.BranchType;
import com.guillaumevdn.questcreator.lib.branch.BranchTypes;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectList;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectRelativeReference;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public class ElementBranch extends TypableContainerElement<BranchType> {

	private ElementQuestObjectList objects = add(new ElementQuestObjectList(false, this, "objects", Need.required(), TextEditorQC.descriptionBranchObjects));
	private ElementQuestObjectRelativeReference startsAt = add(
			new ElementQuestObjectRelativeReference(this, objects, "starts_at", Need.required(), TextEditorQC.descriptionBranchStartsAt));
	private ElementBoolean startsDirectly = addBoolean("starts_directly", Need.optional(true), TextEditorQC.descriptionBranchStartsDirectly);

	public ElementBranch(Element parent, String id, Need need, Text editorDescription) {
		super(BranchTypes.inst(), parent, id, need, editorDescription);
	}

	@Override
	protected final ElementTypableElementType<BranchType> addType() {
		return add(new ElementBranchType(this, "type", TextEditorQC.descriptionBranchType));
	}

	// ----- get
	public ElementQuestObjectList getObjects() {
		return objects;
	}

	public ElementQuestObjectRelativeReference getStartsAt() {
		return startsAt;
	}

	public ElementBoolean getStartsDirectly() {
		return startsDirectly;
	}

	public QuestObjectNode getValidBranchObject(Quest quest, String objectId) {
		QuestObjectNode node = objects.getElement(objectId).orNull();
		if (node != null)
			return node;
		throw new IllegalStateException("couldn't find object with id '" + objectId + "' in branch'" + getId() + "' in model '" + quest.getModelId() + "'");
	}

}
