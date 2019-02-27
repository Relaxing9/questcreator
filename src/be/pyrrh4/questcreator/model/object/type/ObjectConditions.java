package be.pyrrh4.questcreator.model.object.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.SettingGoto;
import be.pyrrh4.questcreator.loadable.setting.complex.ConditionListSetting;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.Goto;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectConditions extends AbstractTimerQuestObject {

	// base
	public ObjectConditions(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.CONDITIONS);
		registerSetting(new SettingEnum<ObjectConditions.Type>("conditions_type", "ALL_CORRECT", false, ObjectConditions.Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSTYPELORE.getLines()));
		registerSetting(new ConditionListSetting(this, "conditions", true, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE.getLines()));
		registerSetting(new SettingGoto("fail_goto", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FAILGOTOLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// location setting
		Player leader = quest.getLeader().getPlayer();
		if (!getLoadSetting("location", LocationSetting.class).isValid(leader, leader)) {
			return CallResult.NONE;
		}
		// check
		List<Player> allPlayers = PCUser.getOnlinePlayers(quest.getUsers());
		int correct = 0;
		ConditionListSetting conditions = getLoadSetting("conditions");
		for (Condition condition : conditions.list().values()) {
			Boolean leaderOnly = condition.getCheckLeaderOnly(leader);
			if (leaderOnly == null) return CallResult.NONE;
			if (leaderOnly ? condition.isValid(leader, leader) : condition.isValid(allPlayers, leader)) {
				correct++;
			}
		}
		// success
		ObjectConditions.Type conditionsType = getSettingEnum("conditions_type", ObjectConditions.Type.class).getParsed(leader);
		if (conditionsType == null) return CallResult.NONE;
		if ((conditionsType.equals(ObjectConditions.Type.ALL_CORRECT) && correct == conditions.list().size())
				|| (conditionsType.equals(ObjectConditions.Type.SINGLE_CORRECT) && correct >= 1)
				|| (conditionsType.equals(ObjectConditions.Type.ALL_INCORRECT) && correct == 0)
				|| (conditionsType.equals(ObjectConditions.Type.SINGLE_INCORRECT) && correct < conditions.list().size())) {
			// take
			for (Condition condition : conditions.list().values()) {
				Boolean take = condition.getTakeAfterCompletion(leader);
				if (take == null) return CallResult.NONE;
				if (take) {
					Boolean leaderOnly = condition.getCheckLeaderOnly(leader);
					if (leaderOnly == null) return CallResult.NONE;
					if (leaderOnly) {
						condition.take(leader, leader);
					} else {
						condition.take(allPlayers, leader);
					}
				}
			}
			// complete
			progress.setCurrent(1D);
			return CallResult.COMPLETE;
		}
		// fail
		else {
			Goto failGoto = getSettingGoto("fail_goto").getParsed(leader);
			if (failGoto != null && !failGoto.getType().equals(Goto.Type.NONE)) {
				activeBranch.getCurrentObjects().setCustomGoto(failGoto);
				progress.setCurrent(1D);
				return CallResult.COMPLETE;
			}
		}
		// no fail goto, so just wait until the conditions are completed
		return CallResult.NONE;
	}

	// type
	public static enum Type {

		ALL_CORRECT,
		SINGLE_CORRECT,
		ALL_INCORRECT,
		SINGLE_INCORRECT;

	}

}
