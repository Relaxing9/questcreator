package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerQuestPointsChange extends TimerObject {

	// base
	private PPString pointsCategory = addComponent(new PPString("points_category", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_POINTSCATEGORYLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "ADD", Operation.class, "operation", false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, null, Integer.MIN_VALUE, Integer.MAX_VALUE, true, SETTINGS_SLOT_START + 2, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_VALUELORE.getLines()));

	public ObjectServerQuestPointsChange(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_QUEST_POINTS_CHANGE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getPointsCategory() {
		return pointsCategory;
	}

	public String getPointsCategory(Player parser) {
		return pointsCategory.getParsedValue(parser);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public PPInteger getValue() {
		return value;
	}

	public Integer getValue(Player parser) {
		return value.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(final Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// set
		Player leader = quest.getLeader().toPlayer();
		String category = getPointsCategory(leader).toLowerCase();
		Operation operation = getOperation(leader);
		Integer value = getValue(leader);
		if (leader != null && operation != null && value != null) {
			for (UserInfo user : affectedUsers) {
				processCategory(user, category, operation, value, quest);
			}

		}// return
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

	private void processCategory(UserInfo user, String category, Operation operation, int value, Quest quest) {
		String statName = "questcreator_points_" + category;
		if (operation.equals(Operation.SET)) {
			GCore.inst().getData().getStatistics().set(statName, user, value);
		} else if (operation.equals(Operation.ADD)) {
			int current = GCore.inst().getData().getStatistics().get(statName, user);
			GCore.inst().getData().getStatistics().set(statName, user, value + current);
		} else if (operation.equals(Operation.TAKE)) {
			int current = GCore.inst().getData().getStatistics().get(statName, user);
			GCore.inst().getData().getStatistics().set(statName, user, value - current);
		}
	}

	// operation
	public static enum Operation {
		SET, ADD, TAKE;
	}

}
