package com.guillaumevdn.questcreator.lib.functional;

import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementChancePercentage;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.checkpoint.element.ElementCheckpoint;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementNotifyQC;
import com.guillaumevdn.questcreator.lib.time.ElementTimeLimitGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementFunctionalQuestObject extends AbstractElementQuestObject {

	private final ElementFunctionalModel parentModel = getSuperElementAsOrNull(ElementFunctionalModel.class);

	// ----- display
	private final ElementNotifyQC startNotify = add(new ElementNotifyQC(this, "start_notify", Need.optional(), TextEditorQC.descriptionQuestObjectStartNotify));
	private final ElementNotifyQC completeNotify = add(
			new ElementNotifyQC(this, "complete_notify", Need.optional(), TextEditorQC.descriptionQuestObjectCompleteNotify));

	// ----- pre-object/checkpoint
	private final ElementDuration startDelay = addDuration("start_delay", Need.optional(), null, null, SlotPlacement.START_ROW,
			TextEditorQC.descriptionQuestObjectWaitTime);
	private final ElementTimeLimitGoto timeLimit = add(
			new ElementTimeLimitGoto(this, "time_limit", Need.optional(), TextEditorQC.descriptionQuestObjectTimeLimit));
	private final ElementChancePercentage executionChance = addChancePercentage("execution_chance", Need.optional(100d), SlotPlacement.SKIP_ONE,
			TextEditorQC.descriptionQuestObjectExecutionChance);
	private final ElementGoto executionChanceFailGoto = add(
			new ElementGoto(this, "progress_chance_fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectExecutionChanceFailGoto));
	private final ElementCheckpoint checkpoint = add(new ElementCheckpoint(this, "checkpoint", Need.optional(), TextEditorQC.descriptionQuestObjectCheckpoint));

	// ----- active object
	private final ElementBoolean addToHistory = addBoolean("add_to_history", Need.optional(true), TextEditorQC.descriptionQuestObjectAddToHistory);
	private final ElementChancePercentage progressChance = addChancePercentage("progress_chance", Need.optional(100d),
			TextEditorQC.descriptionQuestObjectExecutionChance);
	private final ElementGoto progressChanceFailGoto = add(
			new ElementGoto(this, "progress_chance_fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectProgressChanceFailGoto));

	// ----- post
	private final ElementGoto goto_ = add(new ElementGoto(this, "goto", Need.optional(new Goto(GotoType.NONE)), TextEditorQC.descriptionQuestObjectGoto),
			SlotPlacement.START_ROW);
	private final ElementFunctionalBranchReferenceList gotoStartBranches = add(new ElementFunctionalBranchReferenceList(this, parentModel,
			"goto_start_branches", Need.optional(), TextEditorQC.descriptionQuestObjectGotoStartBranches));
	private final ElementFunctionalBranchReferenceList gotoStopBranches = add(new ElementFunctionalBranchReferenceList(this, parentModel, "goto_stop_branches",
			Need.optional(), TextEditorQC.descriptionQuestObjectGotoStopBranches));

	public ElementFunctionalQuestObject(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	@Override
	public final ElementNotifyQC getStartNotify() {
		return startNotify;
	}

	@Override
	public final ElementNotifyQC getCompleteNotify() {
		return completeNotify;
	}

	@Override
	public final ElementDuration getStartDelay() {
		return startDelay;
	}

	@Override
	public final ElementTimeLimitGoto getTimeLimit() {
		return timeLimit;
	}

	@Override
	public final ElementChancePercentage getExecutionChance() {
		return executionChance;
	}

	@Override
	public ElementGoto getExecutionChanceFailGoto() {
		return executionChanceFailGoto;
	}

	@Override
	public final ElementCheckpoint getCheckpoint() {
		return checkpoint;
	}

	@Override
	public final ElementChancePercentage getProgressChance() {
		return progressChance;
	}

	@Override
	public ElementGoto getProgressChanceFailGoto() {
		return progressChanceFailGoto;
	}

	@Override
	public final ElementGoto getGoto() {
		return goto_;
	}

	public final ElementFunctionalBranchReferenceList getGotoStartBranches() {
		return gotoStartBranches;
	}

	public final ElementFunctionalBranchReferenceList getGotoStopBranches() {
		return gotoStopBranches;
	}

	@Override
	public ElementBoolean getAddToHistory() {
		return addToHistory;
	}

}
