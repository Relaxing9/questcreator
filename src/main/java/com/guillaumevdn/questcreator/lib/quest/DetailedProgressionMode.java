package com.guillaumevdn.questcreator.lib.quest;

import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextQC;

/**
 * @author GuillaumeVDN
 */
public enum DetailedProgressionMode {

	VERBOSE(true, true,
			TextQC.textDetailedProgressionBranch,
			TextQC.textDetailedProgressionBranchNoName,
			TextQC.textDetailedProgressionObject,
			TextQC.textDetailedProgressionObjectDistance,
			TextQC.textDetailedProgressionObjectTime,
			TextQC.textDetailedProgressionObjectNoDetail,
			TextQC.textDetailedProgressionObjectNoName,
			TextQC.textDetailedProgressionObjectDelegateHeader,
			TextQC.textDetailedProgressionObjectDelegateHeaderNoName,
			TextQC.textDetailedProgressionObjectDelegate,
			TextQC.textDetailedProgressionObjectDelegateCompleted,
			TextQC.textDetailedProgressionObjectDelegateNoDetail,
			TextQC.textDetailedProgressionObjectDelegateNoDetailCompleted,
			TextQC.textDetailedProgressionObjectDelegateDistance,
			TextQC.textDetailedProgressionObjectDelegateDistanceCompleted,
			TextQC.textDetailedProgressionObjectDelegateTime,
			TextQC.textDetailedProgressionObjectDelegateTimeCompleted,
			TextQC.textDetailedProgressionObjectDelegateNoName,
			TextQC.textDetailedProgressionObjectDelegateNoNameCompleted
			),
	SCOREBOARD(false, true,
			TextQC.textDetailedProgressionScoreboardBranch,
			TextQC.textDetailedProgressionScoreboardBranchNoName,
			TextQC.textDetailedProgressionScoreboardObject,
			TextQC.textDetailedProgressionScoreboardObjectDistance,
			TextQC.textDetailedProgressionScoreboardObjectTime,
			TextQC.textDetailedProgressionScoreboardObjectNoDetail,
			TextQC.textDetailedProgressionScoreboardObjectNoName,
			TextQC.textDetailedProgressionScoreboardObjectDelegateHeader,
			TextQC.textDetailedProgressionScoreboardObjectDelegateHeaderNoName,
			TextQC.textDetailedProgressionScoreboardObjectDelegate,
			TextQC.textDetailedProgressionScoreboardObjectDelegateCompleted,
			TextQC.textDetailedProgressionScoreboardObjectDelegateNoDetail,
			TextQC.textDetailedProgressionScoreboardObjectDelegateNoDetailCompleted,
			TextQC.textDetailedProgressionScoreboardObjectDelegateDistance,
			TextQC.textDetailedProgressionScoreboardObjectDelegateDistanceCompleted,
			TextQC.textDetailedProgressionScoreboardObjectDelegateTime,
			TextQC.textDetailedProgressionScoreboardObjectDelegateTimeCompleted,
			TextQC.textDetailedProgressionScoreboardObjectDelegateNoName,
			TextQC.textDetailedProgressionScoreboardObjectDelegateNoNameCompleted
			),
	PLACEHOLDER(false, false,
			null,
			null,
			TextQC.textDetailedProgressionPlaceholderAPIObject,
			TextQC.textDetailedProgressionPlaceholderAPIObjectDistance,
			TextQC.textDetailedProgressionPlaceholderAPIObjectTime,
			TextQC.textDetailedProgressionPlaceholderAPIObjectNoDetail,
			TextQC.textDetailedProgressionPlaceholderAPIObjectNoName,
			null,
			null,
			TextQC.textDetailedProgressionPlaceholderAPIObject,
			TextQC.textDetailedProgressionPlaceholderAPIObject,
			TextQC.textDetailedProgressionPlaceholderAPIObjectNoDetail,
			TextQC.textDetailedProgressionPlaceholderAPIObjectNoDetail,
			TextQC.textDetailedProgressionPlaceholderAPIObjectDistance,
			TextQC.textDetailedProgressionPlaceholderAPIObjectDistance,
			TextQC.textDetailedProgressionPlaceholderAPIObjectTime,
			TextQC.textDetailedProgressionPlaceholderAPIObjectTime,
			TextQC.textDetailedProgressionPlaceholderAPIObjectNoName,
			TextQC.textDetailedProgressionPlaceholderAPIObjectNoName
			);

	// ----- base
	private final boolean verboseName, verboseObjectiveDetail;

	private final Text textBranch;
	private final Text textBranchNoName;

	private final Text textObject;
	private final Text textObjectNoDetail;
	private final Text textObjectDistance;
	private final Text textObjectTime;
	private final Text textObjectNoName;

	private final Text textObjectDelegateHeader;
	private final Text textObjectDelegateHeaderNoName;

	private final Text textObjectDelegate;
	private final Text textObjectDelegateCompleted;
	private final Text textObjectDelegateNoDetail;
	private final Text textObjectDelegateNoDetailCompleted;
	private final Text textObjectDelegateDistance;
	private final Text textObjectDelegateDistanceCompleted;
	private final Text textObjectDelegateTime;
	private final Text textObjectDelegateTimeCompleted;
	private final Text textObjectDelegateNoName;
	private final Text textObjectDelegateNoNameCompleted;

	DetailedProgressionMode(boolean verboseName, boolean verboseObjectiveDetail,
			Text textBranch,
			Text textBranchNoName,
			Text textObject,
			Text textObjectDistance,
			Text textObjectTime,
			Text textObjectNoDetail,
			Text textObjectNoName,
			Text textObjectDelegateHeader,
			Text textObjectDelegateHeaderNoName,
			Text textObjectDelegate,
			Text textObjectDelegateCompleted,
			Text textObjectDelegateNoDetail,
			Text textObjectDelegateNoDetailCompleted,
			Text textObjectDelegateDistance,
			Text textObjectDelegateDistanceCompleted,
			Text textObjectDelegateTime,
			Text textObjectDelegateTimeCompleted,
			Text textObjectDelegateNoName,
			Text textObjectDelegateNoNameCompleted
			) {
		this.verboseName = verboseName;
		this.verboseObjectiveDetail = verboseObjectiveDetail;
		this.textBranch = textBranch;
		this.textBranchNoName = textBranchNoName;
		this.textObject = textObject;
		this.textObjectDistance = textObjectDistance;
		this.textObjectTime = textObjectTime;
		this.textObjectNoDetail = textObjectNoDetail;
		this.textObjectNoName = textObjectNoName;
		this.textObjectDelegateHeader = textObjectDelegateHeader;
		this.textObjectDelegateHeaderNoName = textObjectDelegateHeaderNoName;
		this.textObjectDelegate = textObjectDelegate;
		this.textObjectDelegateCompleted = textObjectDelegateCompleted;
		this.textObjectDelegateNoDetail = textObjectDelegateNoDetail;
		this.textObjectDelegateNoDetailCompleted = textObjectDelegateNoDetailCompleted;
		this.textObjectDelegateDistance = textObjectDelegateDistance;
		this.textObjectDelegateDistanceCompleted = textObjectDelegateDistanceCompleted;
		this.textObjectDelegateTime = textObjectDelegateTime;
		this.textObjectDelegateTimeCompleted = textObjectDelegateTimeCompleted;
		this.textObjectDelegateNoName = textObjectDelegateNoName;
		this.textObjectDelegateNoNameCompleted = textObjectDelegateNoNameCompleted;
	}

	// ----- get
	public boolean useVerboseNames() {
		return verboseName;
	}

	public boolean useVerboseObjectiveDetail() {
		return verboseObjectiveDetail;
	}

	public Text getTextProgressionBranch() {
		return textBranch;
	}

	public Text getTextProgressionBranchNoName() {
		return textBranchNoName;
	}

	public Text getTextObject() {
		return textObject;
	}

	public Text getTextObjectDistance() {
		return textObjectDistance;
	}

	public Text getTextObjectTime() {
		return textObjectTime;
	}

	public Text getTextObjectNoDetail() {
		return textObjectNoDetail;
	}

	public Text getTextObjectNoName() {
		return textObjectNoName;
	}

	public Text getTextObjectDelegateHeader() {
		return textObjectDelegateHeader;
	}

	public Text getTextObjectDelegateHeaderNoName() {
		return textObjectDelegateHeaderNoName;
	}

	public Text getTextObjectDelegate() {
		return textObjectDelegate;
	}

	public Text getTextObjectDelegateCompleted() {
		return textObjectDelegateCompleted;
	}

	public Text getTextObjectDelegateDistance() {
		return textObjectDelegateDistance;
	}

	public Text getTextObjectDelegateDistanceCompleted() {
		return textObjectDelegateDistanceCompleted;
	}

	public Text getTextObjectDelegateTime() {
		return textObjectDelegateTime;
	}

	public Text getTextObjectDelegateTimeCompleted() {
		return textObjectDelegateTimeCompleted;
	}

	public Text getTextObjectDelegateNoDetail() {
		return textObjectDelegateNoDetail;
	}

	public Text getTextObjectDelegateNoDetailCompleted() {
		return textObjectDelegateNoDetailCompleted;
	}

	public Text getTextObjectDelegateNoName() {
		return textObjectDelegateNoName;
	}

	public Text getTextObjectDelegateNoNameCompleted() {
		return textObjectDelegateNoNameCompleted;
	}

}
