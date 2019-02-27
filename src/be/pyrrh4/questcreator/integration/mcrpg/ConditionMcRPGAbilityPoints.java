package be.pyrrh4.questcreator.integration.mcrpg;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;
import us.eunoians.mcrpg.players.McRPGPlayer;
import us.eunoians.mcrpg.players.PlayerManager;

public class ConditionMcRPGAbilityPoints extends Condition {

	// base
	public ConditionMcRPGAbilityPoints(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMcRPG().CONDITION_MCRPG_ABILITY_POINTS);
		registerSetting(new SettingEnum<Operation>("operation", "EQUALS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingInteger("value", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
		Integer value = getSettingInteger("value").getParsed(parsingPlayer);
		if (operation.equals(Operation.EQUALS)) {
			return PlayerManager.getPlayer(player.getUniqueId()).getAbilityPoints() == value;
		} else if (operation.equals(Operation.DIFFERENT)) {
			return PlayerManager.getPlayer(player.getUniqueId()).getAbilityPoints() == value ? false : true;
		} else if (operation.equals(Operation.AT_LEAST)) {
			return PlayerManager.getPlayer(player.getUniqueId()).getAbilityPoints() >= value;
		} else if (operation.equals(Operation.LESS_THAN)) {
			return PlayerManager.getPlayer(player.getUniqueId()).getAbilityPoints() < value;
		}
		return false;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		if (getTakeAfterCompletion(parsingPlayer)) {
			Integer value = getSettingInteger("value").getParsed(parsingPlayer);
			McRPGPlayer user = PlayerManager.getPlayer(player.getUniqueId());
			int points = user.getAbilityPoints() - value;
			user.setAbilityPoints(points < 0 ? 0 : points);
		}
	}

	// type
	public static enum Operation {
		EQUALS,
		DIFFERENT,
		AT_LEAST,
		LESS_THAN,
	}

}
