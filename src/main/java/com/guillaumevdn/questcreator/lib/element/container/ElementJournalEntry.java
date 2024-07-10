package com.guillaumevdn.questcreator.lib.element.container;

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
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestEndTypeList;

/**
 * @author GuillaumeVDN
 */
public class ElementJournalEntry extends ContainerElement {

	private ElementString entryTitle = addString("entry_title", Need.required(), TextEditorQC.descriptionQuestObjectJournalEntryTitle);
	private ElementString entryDetail = addString("entry_detail", Need.optional(), TextEditorQC.descriptionQuestObjectJournalEntryDetail);
	private ElementQuestEndTypeList endTypes = add(new ElementQuestEndTypeList(this, "end_types", Need.optional(CollectionUtils.asList(QuestEndType.SUCCESS)),
			TextEditorQC.descriptionConditionQuestCompletedEndTypes));

	public ElementJournalEntry(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementString getEntryTitle() {
		return entryTitle;
	}

	public ElementString getEntryDetail() {
		return entryDetail;
	}

	public ElementQuestEndTypeList getEndTypes() {
		return endTypes;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOK;
	}

	@Override
	public List<String> editorCurrentValue() {
		return entryTitle.parseGeneric().ifPresentMap(entryTitle -> CollectionUtils.asList(entryTitle)).orNull();
	}

}
