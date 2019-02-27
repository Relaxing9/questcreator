package be.pyrrh4.questcreator.model.condition.type;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.loadable.setting.SettingModel;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;

public class ConditionQuestCompleted extends Condition {

	// base
	public ConditionQuestCompleted(Loadable<?> parent, String id) {
		super(parent, id, ConditionType.QUEST_COMPLETED);
		registerSetting(new SettingModel("quest", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		Model model = getSettingModel("quest").getParsed(player);
		Integer amount = getSettingInteger("amount").getParsed(player);
		return model == null || amount == null ? false :
			QCUser.get(player).getQuestHistorySize(model.getId()) >= amount;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		Model model = getSettingModel("quest").getParsed(player);
		Integer amount = getSettingInteger("amount").getParsed(player);
		if (model != null && amount != null) {
			QCUser.get(player).removeQuestHistory(model.getId(), amount, false, true);
		}
	}

}
