package be.pyrrh4.questcreator.loadable.setting.complex;

import java.util.List;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.LoadableListSetting;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.questcreator.model.object.Divergence;

public class DivergenceListSetting extends LoadableListSetting<Divergence> {

	// base
	public DivergenceListSetting(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
	}

	// methods
	@Override
	protected Divergence instantiate(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		return new Divergence(parent, id, mandatory, icon, description);
	}

}
