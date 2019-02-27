package be.pyrrh4.questcreator.model.condition.type;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;

public class ConditionMoney extends Condition {

	// base
	public ConditionMoney(Loadable<?> parent, String id) {
		super(parent, id, ConditionType.MONEY);
		registerSetting(new SettingDouble("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		Double amount = getSettingDouble("amount").getParsed(player);
		return amount == null ? false : PyrCore.inst().getVaultIntegration() == null ? false : PyrCore.inst().getVaultIntegration().get(player) >= amount;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		Double amount = getSettingDouble("amount").getParsed(player);
		if (amount != null && PyrCore.inst().getVaultIntegration() != null) {
			PyrCore.inst().getVaultIntegration().take(player, amount);
		}
	}

}
