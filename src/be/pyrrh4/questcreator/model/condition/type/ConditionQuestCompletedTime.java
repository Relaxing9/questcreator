package be.pyrrh4.questcreator.model.condition.type;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.loadable.setting.SettingModel;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;
import be.pyrrh4.questcreator.util.QuestHistoryElement;

public class ConditionQuestCompletedTime extends Condition {

	// base
	public ConditionQuestCompletedTime(Loadable<?> parent, String id) {
		super(parent, id, ConditionType.QUEST_COMPLETED_TIME);
		registerSetting(new SettingModel("quest", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE.getLines()));
		registerSetting(new SettingInteger("max_delay", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_MAXDELAYLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		Model model = getSettingModel("quest").getParsed(player);
		Integer maxDelay = getSettingInteger("max_delay").getParsed(player);
		if (model != null && maxDelay != null) {
			QuestHistoryElement last = QCUser.get(player).getLastQuestHistory(model.getId());
			return last == null ? false : last.getEnded() > System.currentTimeMillis() - Utils.getSecondsInMillis(maxDelay);
		}
		return false;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		Model model = getSettingModel("quest").getParsed(player);
		if (model != null) {
			QCUser.get(player).removeQuestHistory(model.getId(), 1, true, true);
		}
	}

}
