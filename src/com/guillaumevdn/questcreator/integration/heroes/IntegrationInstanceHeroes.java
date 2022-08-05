package com.guillaumevdn.questcreator.integration.heroes;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.heroes.condition.ConditionTypeHeroesLogic;
import com.guillaumevdn.questcreator.integration.heroes.object.TypeServerHeroesLogicXP;
import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.classes.HeroClass;
import com.herocraftonline.heroes.characters.skill.Skill;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceHeroes extends IntegrationInstanceQC {

	public IntegrationInstanceHeroes(Integration integration) {
		super(integration);
		// serializers
		registerSerializer(HeroClass.class, HeroClass::getName, string -> Heroes.getInstance().getClassManager().getClass(string));
		registerSerializer(Skill.class, Skill::getName, string -> Heroes.getInstance().getSkillManager().getSkill(string));
		// conditions
		registerConditionType("HEROES_LOGIC", ConditionTypeHeroesLogic.class);
		// objects
		registerObjectType("SERVER_HEROES_LOGIC_XP", TypeServerHeroesLogicXP.class);
	}

	@Override
	public boolean activate() {
		return super.activate();
	}

	@Override
	public void deactivate() {
		super.deactivate();
	}

}
