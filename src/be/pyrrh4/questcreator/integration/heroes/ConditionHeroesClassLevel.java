package be.pyrrh4.questcreator.integration.heroes;

import org.bukkit.entity.Player;

import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.Hero;
import com.herocraftonline.heroes.characters.classes.HeroClass;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;

public class ConditionHeroesClassLevel extends Condition {

	// base
	public ConditionHeroesClassLevel(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationHeroes().CONDITION_HEROES_CLASS_LEVEL);
		registerSetting(new SettingString("class_name", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSLORE.getLines()));
		registerSetting(new SettingEnum<Type>("class_type", "PRIMARY", false, Type.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSTYPELORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "EQUALS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingDouble("value", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		String className = getSettingString("skill_name").getParsed(parsingPlayer);
		Type classType = getSettingEnum("class_type", Type.class).getParsed(parsingPlayer);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
		Integer value = getSettingInteger("value").getParsed(parsingPlayer);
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
	public void take(Player player, Player parsingPlayer) {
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
