package be.pyrrh4.questcreator.model.condition.type;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;

public class ConditionXpLevel extends Condition {

	// base
	public ConditionXpLevel(Loadable<?> parent, String id) {
		super(parent, id, ConditionType.XP_LEVEL);
		registerSetting(new SettingInteger("level", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_XPLEVELLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		Integer level = getSettingInteger("level").getParsed(player);
		return level == null ? false : player.getLevel() >= level;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		Integer level = getSettingInteger("level").getParsed(player);
		if (level != null) {
			player.setLevel(player.getLevel() - level);
		}
	}

}
