package com.guillaumevdn.questcreator.integration.heroes;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.Hero;
import com.herocraftonline.heroes.characters.classes.HeroClass;

public class ConditionHeroesClassLevel extends Condition {

	// base
	private PPString className = addComponent(new PPString("class_name", this, null, false, 18, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSLORE.getLines()));
	private PPEnum<Type> classType = addComponent(new PPEnum<Type>("class_type", this, "PRIMARY", Type.class, "class type", false, 19, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSTYPELORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 20, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, "1", 0, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

	public ConditionHeroesClassLevel(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationHeroes().CONDITION_HEROES_CLASS_LEVEL, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getClassName() {
		return className;
	}

	public String getClassName(Player parser) {
		return className.getParsedValue(parser);
	}

	public PPEnum<Type> getClassType() {
		return classType;
	}

	public Type getClassType(Player parser) {
		return classType.getParsedValue(parser);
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
		String className = getClassName(parser);
		Type classType = getClassType(parser);
		Operation operation = getOperation(parser);
		Integer value = getValue(parser);
		Hero hero = Heroes.getInstance().getCharacterManager().getHero(player);
		HeroClass heroClass = classType.equals(Type.PRIMARY) ? hero.getHeroClass() : hero.getSecondClass();
		if (className != null ? Utils.equals(heroClass, Heroes.getInstance().getClassManager().getClass(className)) : true) {
			if (operation.equals(Operation.EQUALS)) {
				return hero.getLevel() == value;
			} else if (operation.equals(Operation.DIFFERENT)) {
				return hero.getLevel() == value ? false : true;
			} else if (operation.equals(Operation.AT_LEAST)) {
				return hero.getLevel() >= value;
			} else if (operation.equals(Operation.LESS_THAN)) {
				return hero.getLevel() < value;
			}
		}
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		// TODO : take for those as well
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
