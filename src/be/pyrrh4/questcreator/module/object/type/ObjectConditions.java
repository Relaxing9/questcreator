package be.pyrrh4.questcreator.module.object.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.Goto;
import be.pyrrh4.questcreator.module.condition.Condition;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.util.parseable.list.LPCondition;
import be.pyrrh4.questcreator.util.parseable.primitive.PPGoto;

public class ObjectConditions extends TimerObject {

	// base
	private PPEnum<ObjectConditions.Type> conditionsType = addComponent(new PPEnum<ObjectConditions.Type>("conditions_type", this, "ALL_CORRECT", ObjectConditions.Type.class, "conditions type", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSTYPELORE.getLines()));
	private LPCondition conditions = addComponent(new LPCondition("conditions", this, true, 19, EditorGUI.ICON_CONDITION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CONDITIONSLORE.getLines()));
	private PPGoto failGoto = addComponent(new PPGoto("fail_goto", this, null, false, 20, EditorGUI.ICON_GOTO, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FAILGOTOLORE.getLines()));

	public ObjectConditions(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.CONDITIONS, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	public PPEnum<ObjectConditions.Type> getConditionsType() {
		return conditionsType;
	}

	public ObjectConditions.Type getConditionsType(Player parser) {
		return conditionsType.getParsedValue(parser);
	}

	public LPCondition getConditions() {
		return conditions;
	}

	public PPGoto getFailGoto() {
		return failGoto;
	}

	public Goto getFailGoto(Player parser) {
		return failGoto.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// location setting
		Player leader = quest.getLeader().getPlayer();
		if (!getLocation().isValid(leader, leader)) {
			return CallResult.NONE;
		}
		// check
		List<Player> allPlayers = PCUser.getOnlinePlayers(quest.getUsers());
		int correct = 0;
		for (Condition condition : conditions.getElements().values()) {
			Boolean leaderOnly = condition.getCheckLeaderOnly(leader);
			if (leaderOnly == null) return CallResult.NONE;
			if (leaderOnly ? condition.isValid(leader, leader) : condition.isValid(allPlayers, leader)) {
				correct++;
			}
		}
		// success
		ObjectConditions.Type conditionsType = getConditionsType(leader);
		if (conditionsType == null) return CallResult.NONE;
		if ((conditionsType.equals(ObjectConditions.Type.ALL_CORRECT) && correct == conditions.getElements().size())
				|| (conditionsType.equals(ObjectConditions.Type.SINGLE_CORRECT) && correct >= 1)
				|| (conditionsType.equals(ObjectConditions.Type.ALL_INCORRECT) && correct == 0)
				|| (conditionsType.equals(ObjectConditions.Type.SINGLE_INCORRECT) && correct < conditions.getElements().size())) {
			// take
			for (Condition condition : conditions.getElements().values()) {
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
			Goto failGoto = getFailGoto(leader);
			if (failGoto != null && !failGoto.getType().equals(Goto.Type.NONE)) {
				activeBranch.getCurrentGroup().setCustomGoto(failGoto);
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
