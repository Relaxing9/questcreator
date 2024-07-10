package com.guillaumevdn.questcreator.integration.heroes.condition;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.heroes.element.ElementHeroClass;
import com.guillaumevdn.questcreator.integration.heroes.element.ElementHeroSkill;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.herocraftonline.heroes.Heroes;
import com.herocraftonline.heroes.characters.Hero;
import com.herocraftonline.heroes.characters.classes.HeroClass;
import com.herocraftonline.heroes.characters.skill.Skill;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeHeroesLogic extends ConditionType {

	public ConditionTypeHeroesLogic(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementHeroClass(condition, "class", Need.optional(), TextEditorQC.descriptionIntegrationHeroesClass));
		condition.add(new ElementHeroSkill(condition, "skill", Need.optional(), TextEditorQC.descriptionIntegrationHeroesSkill)); // FIXME : those fields aren't
																																	// documented in doc
																																	// :PepeHands:
		condition.add(new ElementString(condition, "logic", Need.required(),
				ConditionTypeLogic.buildLogicDescription("{hero_level}", "{class_id}", "{class_xp}", "{class_level}", "{skill_level}")));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
			HeroClass heroClass = condition.directParseOrNull("class", replacer);
			Skill skill = condition.directParseOrNull("skill", replacer);

			Hero hero = Heroes.getInstance().getCharacterManager().getHero(player);
			int heroLevel = hero.getLevel();
			String classId = hero.getHeroClass().getName();
			double classXp = heroClass != null && !heroClass.equals(hero.getHeroClass()) ? 0 : hero.getExperience(heroClass);
			int classLevel = heroClass != null && !heroClass.equals(hero.getHeroClass()) ? 0 : hero.getLevel(heroClass);
			int skillLevel = skill == null || !hero.canUseSkill(skill) ? 0 : hero.getSkillLevel(skill);

			WorkerQC.inst().logSpam(null, null, player,
					() -> ">>>> expecting logic '" + logic + "'" + ", class " + (heroClass == null ? "null" : heroClass.getName()) + "', skill "
							+ (skill == null ? "null" : skill.getName()) + ", heroLevel " + heroLevel + ", classId " + classId + ", classXp " + classXp
							+ ", classLevel " + classLevel + ", skillLevel " + skillLevel);

			return LogicUtils.match(logic, replacer.cloneReplacer().formatNumbers(false).with("{hero_level}", () -> heroLevel).with("{class_id}", () -> classId)
					.with("{class_xp}", () -> classXp).with("{class_level}", () -> classLevel).with("{skill_level}", () -> skillLevel));
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
