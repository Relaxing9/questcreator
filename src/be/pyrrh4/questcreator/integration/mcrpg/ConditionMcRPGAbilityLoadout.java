package be.pyrrh4.questcreator.integration.mcrpg;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;
import us.eunoians.mcrpg.players.PlayerManager;
import us.eunoians.mcrpg.types.UnlockedAbilities;

public class ConditionMcRPGAbilityLoadout extends Condition {

	// base
	public ConditionMcRPGAbilityLoadout(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationMcRPG().CONDITION_MCRPG_ABILITY_LOADOUT);
		registerSetting(new SettingEnum<UnlockedAbilities>("ability", null, true, UnlockedAbilities.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MCRPGABILITYLORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "HAS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		UnlockedAbilities ability = getSettingEnum("ability", UnlockedAbilities.class).getParsed(parsingPlayer);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
		return operation.equals(PlayerManager.getPlayer(player.getUniqueId()).getAbilityLoadout().contains(ability) ? Operation.HAS : Operation.HAS_NOT);
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
	}

	// operation
	public static enum Operation {
		HAS, HAS_NOT;
	}

}
