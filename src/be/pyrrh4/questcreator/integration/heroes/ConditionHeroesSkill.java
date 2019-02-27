package be.pyrrh4.questcreator.integration.heroes;

import org.bukkit.entity.Player;

import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.Hero;
import com.herocraftonline.heroes.characters.skill.Skill;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;

public class ConditionHeroesSkill extends Condition {

	// base
	public ConditionHeroesSkill(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationHeroes().CONDITION_HEROES_SKILL_LEVEL);
		registerSetting(new SettingString("skill_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLLORE.getLines()));
		registerSetting(new SettingEnum<Type>("skill_type", "PRIMARY", false, Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESSKILLTYPELORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "EQUALS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingDouble("value", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		String skillName = getSettingString("skill_name").getParsed(parsingPlayer);
		Type skillType = getSettingEnum("skill_type", Type.class).getParsed(parsingPlayer);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
		Integer value = getSettingInteger("value").getParsed(parsingPlayer);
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
	public void take(Player player, Player parsingPlayer) {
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
