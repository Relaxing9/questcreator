package com.guillaumevdn.questcreator.lib.branch;

import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementTypes;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public final class BranchTypes extends TypableElementTypes<BranchType> {

	public BranchTypes() {
		super(BranchType.class);
	}

	// ----- types
	public final BranchTypeNone 	NONE 	= register(new BranchTypeNone("NONE"));
	public final BranchTypeSecret 	SECRET 	= register(new BranchTypeSecret("SECRET"));

	// ----- values
	public static BranchTypes inst() {
		return QuestCreator.inst().getBranchTypes();
	}

	@Override
	public BranchType defaultValue() {
		return NONE;
	}

}
