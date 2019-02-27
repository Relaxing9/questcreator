package be.pyrrh4.questcreator.loadable.setting.complex;

import java.util.List;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.LoadableListSetting;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.questcreator.model.Branch;

public class BranchListSetting extends LoadableListSetting<Branch> {

	// base
	public BranchListSetting(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
	}

	// methods
	@Override
	protected Branch instantiate(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		return new Branch(parent, id, mandatory, icon, description);
	}
	
}
