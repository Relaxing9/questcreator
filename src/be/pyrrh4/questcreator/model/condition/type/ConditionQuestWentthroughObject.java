package be.pyrrh4.questcreator.model.condition.type;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.SettingModel;
import be.pyrrh4.questcreator.model.Branch;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;
import be.pyrrh4.questcreator.model.object.QObject;
import be.pyrrh4.questcreator.util.FollowedObjectData;
import be.pyrrh4.questcreator.util.QuestHistoryElement;

// TODO : add amount here maybe ?
public class ConditionQuestWentthroughObject extends Condition {

	// base
	public ConditionQuestWentthroughObject(Loadable<?> parent, String id) {
		super(parent, id, ConditionType.QUEST_WENTTHROUGH_OBJECT);
		registerSetting(new SettingModel("quest", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE.getLines()));
		registerSetting(new SettingString("branch", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BRANCHLORE.getLines()));
		registerSetting(new SettingString("object", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OBJECTLORE.getLines()));
		registerSetting(new SettingBoolean("check_last_completion_only", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_CHECKLASTCOMPLETIONONLYLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		// settings
		Model model = getSettingModel("quest").getParsed(player);
		if (model == null) return false;
		Branch branch = model.getBranch(getSettingString("branch").getParsed(player));
		if (branch == null) return false;
		QObject object = branch.getObject(getSettingString("object").getParsed(player));
		if (object == null) return false;

		// check
		return has(parsingPlayer, model, branch, object, getSettingBoolean("check_last_completion_only").getParsed(player));
	}

	public static boolean has(Player player, Model model, Branch branch, QObject object, boolean lastCompletionOnly) {
		// active quest
		Quest activeQuest = QuestCreator.inst().getData().getQuests().getElement(new PCUser(player), model.getId());
		if (activeQuest != null) {
			for (FollowedObjectData followed : activeQuest.getFollowedPath()) {
				if (followed.equals(branch.getId(), object.getId())) {
					return true;
				}
			}
		}

		// completed quests
		QCUser user = QCUser.get(player);
		for (QuestHistoryElement completedQuest : user.getQuestHistory(model.getId())) {
			for (FollowedObjectData followed : completedQuest.getFollowedPath()) {
				if (followed.equals(branch.getId(), object.getId())) {
					return true;
				}
			}
			if (lastCompletionOnly) {
				return false;
			}
		}

		// hasn't
		return false;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
	}

}
