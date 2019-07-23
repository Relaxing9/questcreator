package com.guillaumevdn.questcreator.integration.mcmmo;

import java.util.List;

import org.bukkit.entity.Player;

import com.gmail.nossr50.api.ExperienceAPI;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerMcMMOXpChange extends TimerObject {

	// base
	private PPString skillName = addComponent(new PPString("skill_name", this, null, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MCMMOSKILLLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "ADD_RAW", Operation.class, "operation", false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

	public ObjectServerMcMMOXpChange(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMcMMO().OBJECT_SERVER_MCMMO_XP_CHANGE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getSkillName() {
		return skillName;
	}

	public String getSkillName(Player parser) {
		return skillName.getParsedValue(parser);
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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// progress conditions
		if (!checkAndTakeProgressConditions(quest)) {
			return CallResult.NONE;
		}
		// progress
		Player leader = quest.getLeader().toPlayer();
		String skillName = getSkillName(leader);
		Operation operation = getOperation(leader);
		Integer value = getValue(leader);
		for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
			if (operation.equals(Operation.ADD_RAW)) {
				ExperienceAPI.addRawXP(pl, skillName, value);
			} else if (operation.equals(Operation.ADD_MULTIPLIED)) {
				ExperienceAPI.addMultipliedXP(pl, skillName, Math.round(value));
			} else if (operation.equals(Operation.ADD_MODIFIED)) {
				ExperienceAPI.addModifiedXP(pl, skillName, Math.round(value));
			} else if (operation.equals(Operation.SET)) {
				ExperienceAPI.setXP(pl, skillName, Math.round(value));
			} else if (operation.equals(Operation.TAKE)) {
				ExperienceAPI.removeXP(pl, skillName, Math.round(value));
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		ADD_RAW, ADD_MULTIPLIED, ADD_MODIFIED, SET, TAKE;
	}

}
