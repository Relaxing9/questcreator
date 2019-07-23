package com.guillaumevdn.questcreator.integration.heroes;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.Hero;
import com.herocraftonline.heroes.characters.classes.HeroClass;

public class ObjectServerHeroesXpChange extends TimerObject {

	// base
	private PPString className = addComponent(new PPString("class_name", this, null, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HEROESCLASSLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "ADD", Operation.class, "operation", false, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPDouble value = addComponent(new PPDouble("value", this, "1", 0d, Double.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 3, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

	public ObjectServerHeroesXpChange(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationHeroes().OBJECT_SERVER_HEROES_XP_CHANGE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getClassName() {
		return className;
	}

	public String getClassName(Player parser) {
		return className.getParsedValue(parser);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public PPDouble getValue() {
		return value;
	}

	public Double getValue(Player parser) {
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
		String className = getClassName(leader);
		Operation operation = getOperation(leader);
		Double value = getValue(leader);
		for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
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
