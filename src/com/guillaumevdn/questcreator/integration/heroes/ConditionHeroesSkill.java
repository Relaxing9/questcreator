package com.guillaumevdn.questcreator.integration.heroes;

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
import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.Hero;
import com.herocraftonline.heroes.characters.skill.Skill;

public class ConditionHeroesSkill extends Condition {

	// base
	private PPString skillName = addComponent(new PPString("skill_name", this, null, false, 18, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLLORE.getLines()));
	private PPEnum<Type> skillType = addComponent(new PPEnum<Type>("skill_type", this, "PRIMARY", Type.class, "skill type", false, 19, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLTYPELORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 20, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, "1", 0, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

	public ConditionHeroesSkill(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationHeroes().CONDITION_HEROES_SKILL_LEVEL, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getSkillName() {
		return skillName;
	}

	public String getSkillName(Player parser) {
		return skillName.getParsedValue(parser);
	}

	public PPEnum<Type> getSkillType() {
		return skillType;
	}

	public Type getSkillType(Player parser) {
		return skillType.getParsedValue(parser);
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
		Type skillType = getSkillType(parser);
		Operation operation = getOperation(parser);
		Integer value = getValue(parser);
		Hero hero = Heroes.getInstance().getCharacterManager().getHero(player);
		Skill skill = Heroes.getInstance().getSkillManager().getSkill(skillName);
		if ((skillType.equals(Type.PRIMARY) && hero.canPrimaryUseSkill(skill)) || (skillType.equals(Type.SECONDARY) && hero.canPrimaryUseSkill(skill))) {
			if (operation.equals(Operation.EQUALS)) {
				return hero.getSkillLevel(skill) == value;
			} else if (operation.equals(Operation.DIFFERENT)) {
				return hero.getSkillLevel(skill) == value ? false : true;
			} else if (operation.equals(Operation.AT_LEAST)) {
				return hero.getSkillLevel(skill) >= value;
			} else if (operation.equals(Operation.LESS_THAN)) {
				return hero.getSkillLevel(skill) < value;
			}
		}
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

	// type
	public static enum Type {
		PRIMARY, SECONDARY;
	}

	// operation
	public static enum Operation {
		EQUALS,
		DIFFERENT,
		AT_LEAST,
		LESS_THAN,
	}

}
