package be.pyrrh4.questcreator.loadable;

import java.util.List;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.questcreator.loadable.setting.SettingCooldown;
import be.pyrrh4.questcreator.loadable.setting.SettingGoto;
import be.pyrrh4.questcreator.loadable.setting.SettingModel;

public abstract class QCLoadable<T> extends Loadable<T> {

	// base
	public QCLoadable(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
	}

	// settings getters
	public SettingCooldown getSettingCooldown(String id) {
		return (SettingCooldown) getSetting(id);
	}

	public SettingGoto getSettingGoto(String id) {
		return (SettingGoto) getSetting(id);
	}

	public SettingModel getSettingModel(String id) {
		return (SettingModel) getSetting(id);
	}

}
