package com.guillaumevdn.questcreator.lib.branch;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementType;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;

/**
 * @author GuillaumeVDN
 */
public abstract class BranchType extends TypableElementType<ElementBranch> {

	public BranchType(String id, Mat icon) {
		super(id, icon);
	}

}
