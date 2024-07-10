package com.guillaumevdn.questcreator.lib.functional;

import java.io.File;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.container.ElementWorldRestriction;
import com.guillaumevdn.gcore.lib.element.type.map.ElementStringMap;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;

/**
 * @author GuillaumeVDN
 */
public class ElementFunctionalModel extends AbstractElementModel {

	private ElementBoolean autoStart = addBoolean("auto_start", Need.optional(true), TextEditorQC.descriptionModelFunctionalAutoStart);
	private ElementInteger maxCompletions = addInteger("max_completions", Need.optional(-1), -1, TextEditorQC.descriptionQuestCompletionMaxCompletions);

	private ElementWorldRestriction worldRestriction = addWorldRestriction("world_restriction", Need.optional(), TextEditorQC.descriptionModelWorldRestriction);

	private ElementStringMap modelVariables = addStringMap("model_variables", Need.optional(), TextEditorQC.descriptionModelModelVariables);

	private ElementFunctionalBranchList branches = add(
			new ElementFunctionalBranchList(this, "branches", Need.required(), TextEditorQC.descriptionModelBranches), SlotPlacement.START_ROW);

	public ElementFunctionalModel(File file, String id) {
		super(file, id);
	}

	// ----- get
	public ElementBoolean getAutoStart() {
		return autoStart;
	}

	@Override
	public ElementInteger getMaxCompletions() {
		return maxCompletions;
	}

	@Override
	public ElementWorldRestriction getWorldRestriction() {
		return worldRestriction;
	}

	@Override
	public ElementStringMap getModelVariables() {
		return modelVariables;
	}

	public ElementFunctionalBranchList getBranches() {
		return branches;
	}

	// ----- methods
	@Override
	public Mat editorIconType() {
		return CommonMats.COMMAND_BLOCK;
	}

}
