package be.pyrrh4.questcreator.model.condition.type;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.Perm;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingPerm;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;

public class ConditionPermission extends Condition {

	// base
	public ConditionPermission(Loadable<?> parent, String id) {
		super(parent, id, ConditionType.PERMISSION);
		registerSetting(new SettingPerm("permission", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_PERMISSIONLORE.getLines()));
	}

	// get
	public Perm getPermission(Player parsing) {
		return getSettingPerm("permission").getParsed(parsing);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		Perm permission = getPermission(player);
		return permission == null ? false : permission.has(player);
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
	}

}
