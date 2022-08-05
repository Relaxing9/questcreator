package com.guillaumevdn.questcreator.lib.branch;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;

/**
 * @author GuillaumeVDN
 */
public final class BranchTypeNone extends BranchType {

	public BranchTypeNone(String id) {
		super(id, CommonMats.GOLD_INGOT);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementBranch branch) {
		super.doFillTypeSpecificElements(branch);
		branch.addString("display_name", Need.optional(), TextEditorQC.descriptionBranchDisplayName);
	}

}
