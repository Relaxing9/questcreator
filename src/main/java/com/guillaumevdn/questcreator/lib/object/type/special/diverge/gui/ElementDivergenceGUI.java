package com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementDivergenceGUI extends ContainerElement {

	private ElementInteger slot = addInteger("slot", Need.required(), 0, 54, TextEditorQC.descriptionDivergenceGUISlot);
	private ElementItem item = addItem("item", Need.required(), ElementItemMode.BUILDABLE, TextEditorQC.descriptionDivergenceGUIItem);
	private ElementItem redoItem = addItem("redo_item", Need.optional(), ElementItemMode.BUILDABLE, TextEditorQC.descriptionDivergenceGUIRedoItem);
	private ElementItem unavailableItem = addItem("unavailable_item", Need.optional(), ElementItemMode.BUILDABLE,
			TextEditorQC.descriptionDivergenceGUIUnavailableItem);
	private ElementInteger maxCompletions = addInteger("max_completions", Need.optional(), 0, TextEditorQC.descriptionDivergenceGUIMaxCompletions);
	private ElementConditions conditions = add(new ElementConditions(this, "conditions", Need.optional(), TextEditorQC.descriptionDivergenceGUIConditions));
	private ElementGoto goto_ = add(new ElementGoto(this, "goto", Need.required(), TextEditorQC.descriptionDivergenceGUIGoto));

	public ElementDivergenceGUI(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementInteger getSlot() {
		return slot;
	}

	public ElementItem getItem() {
		return item;
	}

	public ElementItem getRedoItem() {
		return redoItem;
	}

	public ElementItem getUnavailableItem() {
		return unavailableItem;
	}

	public ElementInteger getMaxCompletions() {
		return maxCompletions;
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
		List<String> result = CollectionUtils.asList(item.parseGeneric().ifPresentMap(item -> ItemUtils.describeSingleLine(item)).orElse("/"));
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
