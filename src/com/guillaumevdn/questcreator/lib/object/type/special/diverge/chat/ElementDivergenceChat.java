package com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat;

import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementText;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementDivergenceChat extends ContainerElement {

	private ElementText text = addText("text", Need.required(), TextEditorQC.descriptionDivergenceChatText);
	private ElementText redoText = addText("redo_text", Need.optional(), TextEditorQC.descriptionDivergenceChatRedoText);
	private ElementText unavailableText = addText("unavailable_text", Need.optional(), TextEditorQC.descriptionDivergenceChatUnavailableText);
	private ElementInteger maxCompletions = addInteger("max_completions", Need.optional(), 0, TextEditorQC.descriptionDivergenceChatMaxCompletions);
	private ElementConditions conditions = add(new ElementConditions(this, "conditions", Need.optional(), TextEditorQC.descriptionDivergenceChatConditions));
	private ElementGoto goto_ = add(new ElementGoto(this, "goto", Need.required(), TextEditorQC.descriptionDivergenceChatGoto));

	public ElementDivergenceChat(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementText getText() {
		return text;
	}

	public ElementText getRedoText() {
		return redoText;
	}

	public ElementText getUnavailableText() {
		return unavailableText;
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

	@Override
	public List<String> editorCurrentValue() {	
		List<String> result = text.parseGeneric().ifPresentMap(Text::parseLines).orEmptyList();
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
