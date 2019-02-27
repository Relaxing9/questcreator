package be.pyrrh4.questcreator.integration.heroes;

import org.bukkit.entity.Player;

import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.Hero;
import com.herocraftonline.heroes.characters.classes.HeroClass;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerHeroesXpChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerHeroesXpChange(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationHeroes().OBJECT_SERVER_HEROES_XP_CHANGE);
		registerSetting(new SettingString("class_name", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSLORE.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "ADD", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingDouble("value", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		String className = getSettingString("class_name").getParsed(leader);
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		Double value = getSettingDouble("value").getParsed(leader);
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			Hero hero = Heroes.getInstance().getCharacterManager().getHero(pl);
			HeroClass heroClass = className != null ? Heroes.getInstance().getClassManager().getClass(className) : hero.getHeroClass();
			if (operation.equals(Operation.ADD)) {
				hero.addExp(value, heroClass, pl.getLocation());
			} else if (operation.equals(Operation.TAKE)) {
				hero.addExp(-value, heroClass, pl.getLocation());
			} else if (operation.equals(Operation.SET)) {
				if (value > 0D) {
					double current = hero.getExperience(heroClass);
					if (value > current) {
						hero.addExp(value - current, heroClass, pl.getLocation());
					} else if (value < current) {
						hero.addExp(-(current - value), heroClass, pl.getLocation());
					}
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		ADD, SET, TAKE;
	}

}
