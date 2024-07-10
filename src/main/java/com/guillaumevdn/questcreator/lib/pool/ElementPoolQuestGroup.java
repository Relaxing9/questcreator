package com.guillaumevdn.questcreator.lib.pool;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestEndTypeList;

/**
 * @author GuillaumeVDN
 */
public class ElementPoolQuestGroup extends ContainerElement {

	private ElementConditions processConditions = add(
			new ElementConditions(this, "process_conditions", Need.optional(), TextEditorQC.descriptionPoolQuestGroupProcessConditions));
	private ElementInteger amount = addInteger("amount", Need.optional(1), TextEditorQC.descriptionPoolQuestGroupAmount);
	private ElementBoolean preResetTokens = addBoolean("pre_reset_tokens", Need.optional(true), TextEditorQC.descriptionPoolQuestGroupPreResetTokens);
	private ElementBoolean preStop = addBoolean("pre_stop", Need.optional(true), TextEditorQC.descriptionPoolQuestGroupPreStop);
	private ElementBoolean preResetHistory = addBoolean("pre_reset_history", Need.optional(true), TextEditorQC.descriptionPoolQuestGroupPreResetHistory);
	private ElementBoolean selectedResetTokens = addBoolean("selected_reset_tokens", Need.optional(false),
			TextEditorQC.descriptionPoolQuestGroupSelectedResetTokens);
	private ElementBoolean selectedStop = addBoolean("selected_stop", Need.optional(false), TextEditorQC.descriptionPoolQuestGroupSelectedStop);
	private ElementBoolean selectedResetHistory = addBoolean("selected_reset_history", Need.optional(false),
			TextEditorQC.descriptionPoolQuestGroupSelectedResetHistory);
	private ElementQuestEndTypeList refundTokensOnEndType = add(new ElementQuestEndTypeList(this, "refund_token_on_end_types",
			Need.optional(CollectionUtils.asList(QuestEndType.CANCEL)), TextEditorQC.descriptionPoolQuestGroupRefundTokenOnEndTypes));
	private ElementInteger minTokens = addInteger("min_tokens", Need.optional(1), TextEditorQC.descriptionPoolQuestGroupMinTokens);
	private ElementInteger maxTokens = addInteger("max_tokens", Need.optional(1), TextEditorQC.descriptionPoolQuestGroupMaxTokens);

	public ElementPoolQuestGroup(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementConditions getProcessConditions() {
		return processConditions;
	}

	public ElementInteger getAmount() {
		return amount;
	}

	public ElementBoolean getPreResetTokens() {
		return preResetTokens;
	}

	public ElementBoolean getPreStop() {
		return preStop;
	}

	public ElementBoolean getPreResetHistory() {
		return preResetHistory;
	}

	public ElementBoolean getSelectedResetHistory() {
		return selectedResetHistory;
	}

	public ElementBoolean getSelectedStop() {
		return selectedStop;
	}

	public ElementBoolean getSelectedResetTokens() {
		return selectedResetTokens;
	}

	public ElementQuestEndTypeList getRefundTokensOnEndType() {
		return refundTokensOnEndType;
	}

	public ElementInteger getMinTokens() {
		return minTokens;
	}

	public ElementInteger getMaxTokens() {
		return maxTokens;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOK;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> desc = new ArrayList<>();
		if (processConditions.getConditions().size() != 0)
			desc.add("has process conditions");
		if (preResetTokens.parseGeneric().orElse(true))
			desc.add("pre-reset tokens");
		if (preStop.parseGeneric().orElse(false))
			desc.add("pre-stop");
		if (preResetHistory.parseGeneric().orElse(false))
			desc.add("pre-reset history");
		if (selectedResetTokens.parseGeneric().orElse(true))
			desc.add("selected reset tokens");
		if (selectedStop.parseGeneric().orElse(false))
			desc.add("selected stop");
		if (selectedResetHistory.parseGeneric().orElse(false))
			desc.add("selected reset history");
		refundTokensOnEndType.parseGeneric().ifPresentDo(endTypes -> desc.add("refund token on " + StringUtils.toTextString(", ", endTypes)));
		amount.parseGeneric().ifPresentDo(amount -> desc.add("give tokens to " + StringUtils.pluralizeAmountDesc("quest", amount) + " of the group"));
		int min = minTokens.parseGeneric().orElse(1);
		int max = maxTokens.parseGeneric().orElse(1);
		if (min == max) {
			desc.add("give " + StringUtils.pluralizeAmountDesc("token", min));
		} else {
			desc.add("give " + min + " to " + StringUtils.pluralizeAmountDesc("token", max));
		}
		return !desc.isEmpty() ? desc : null;
	}

}
