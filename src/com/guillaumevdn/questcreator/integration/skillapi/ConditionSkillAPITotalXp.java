package com.guillaumevdn.questcreator.integration.skillapi;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.player.PlayerData;

public class ConditionSkillAPITotalXp extends Condition {

	// base
	private PPString skillName = addComponent(new PPString("skill_name", this, null, false, 18, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPISKILLLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 20, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, "1", 0, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

	public ConditionSkillAPITotalXp(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationSkillAPI().CONDITION_SKILLAPI_TOTALXP, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
	public boolean isValid(Player player, Player parser, Quest quest) {
		String skillName = getSkillName(parser);
		Operation operation = getOperation(parser);
		Integer value = getValue(parser);
		PlayerData data = SkillAPI.getPlayerData(player);
		if (SkillAPI.getClasses().containsKey(skillName) && data.hasClass(SkillAPI.getClasses().get(skillName).getGroup())) {
			if (operation.equals(Operation.EQUALS)) {
				return data.getClass(skillName).getTotalExp() == value;
			} else if (operation.equals(Operation.DIFFERENT)) {
				return data.getClass(skillName).getTotalExp() == value ? false : true;
			} else if (operation.equals(Operation.AT_LEAST)) {
				return data.getClass(skillName).getTotalExp() >= value;
			} else if (operation.equals(Operation.LESS_THAN)) {
				return data.getClass(skillName).getTotalExp() < value;
			}
		}
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

	// type
	public static enum Operation {

		EQUALS,
		DIFFERENT,
		AT_LEAST,
		LESS_THAN,

	}

}
