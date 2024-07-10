package com.guillaumevdn.questcreator.integration.skillapi.condition;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.skillapi.element.ElementSkillAPIClass;
import com.guillaumevdn.questcreator.integration.skillapi.element.ElementSkillAPISkill;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.classes.RPGClass;
import com.sucy.skill.api.player.PlayerData;
import com.sucy.skill.api.skills.Skill;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeSkillAPILogic extends ConditionType {

	public ConditionTypeSkillAPILogic(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementSkillAPIClass(condition, "class", Need.optional(), TextEditorQC.descriptionIntegrationSkillAPIClass));
		condition.add(new ElementSkillAPISkill(condition, "skill", Need.optional(), TextEditorQC.descriptionIntegrationSkillAPISkill));
		condition.add(new ElementString(condition, "logic", Need.required(),
				ConditionTypeLogic.buildLogicDescription("{main_class_name}", "{main_class_xp}", "{main_class_level}", "{main_class_points}",
						"{main_class_health}", "{main_class_mana}", "{class_xp}", "{class_level}", "{class_points}", "{class_health}", "{class_mana}",
						"{skill_level}", "{skill_points}")));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
			RPGClass rpgClass = condition.directParseOrNull("class", replacer);
			Skill skill = condition.directParseOrNull("skill", replacer);

			PlayerData data = SkillAPI.getPlayerData(player);
			String mainClassId = data.getMainClass().getData().getName();
			double mainClassXp = data.getMainClass().getExp();
			int mainClassLevel = data.getMainClass().getLevel();
			int mainClassPoints = data.getMainClass().getPoints();
			double mainClassHealth = data.getMainClass().getHealth();
			double mainClassMana = data.getMainClass().getMana();
			double classXp = rpgClass != null && !data.hasClass(rpgClass.getName()) ? 0d : data.getClass(rpgClass.getName()).getExp();
			int classLevel = rpgClass != null && !data.hasClass(rpgClass.getName()) ? 0 : data.getClass(rpgClass.getName()).getLevel();
			int classPoints = rpgClass != null && !data.hasClass(rpgClass.getName()) ? 0 : data.getClass(rpgClass.getName()).getPoints();
			double classHealth = rpgClass != null && !data.hasClass(rpgClass.getName()) ? 0 : data.getClass(rpgClass.getName()).getHealth();
			double classMana = rpgClass != null && !data.hasClass(rpgClass.getName()) ? 0 : data.getClass(rpgClass.getName()).getMana();
			int skillLevel = skill != null && !data.hasSkill(skill.getName()) ? 0 : data.getSkill(skill.getName()).getLevel();
			int skillPoints = skill != null && !data.hasSkill(skill.getName()) ? 0 : data.getSkill(skill.getName()).getPoints();

			WorkerQC.inst().logSpam(fromQuest, null, player,
					() -> ">>>> expecting logic '" + logic + "'" + ", class " + (rpgClass == null ? "null" : rpgClass.getName()) + "', skill "
							+ (skill == null ? "null" : skill.getName()) + ", mainClassId " + mainClassId + ", mainClassXp " + mainClassXp + ", mainClassLevel "
							+ mainClassLevel + ", mainClassPoints " + mainClassPoints + ", mainClassHealth " + mainClassHealth + ", mainClassMana "
							+ mainClassMana + ", classXp " + classXp + ", classLevel " + classLevel + ", classPoints " + classPoints + ", classHealth "
							+ classHealth + ", classMana " + classMana + ", skillLevel " + skillLevel + ", skillPoints " + skillPoints);

			return LogicUtils.match(logic,
					replacer.cloneReplacer().formatNumbers(false).with("{main_class_id}", () -> mainClassId).with("{main_class_xp}", () -> mainClassXp)
							.with("{main_class_level}", () -> mainClassLevel).with("{main_class_points}", () -> mainClassPoints)
							.with("{main_class_health}", () -> mainClassHealth).with("{main_class_mana}", () -> mainClassMana).with("{class_xp}", () -> classXp)
							.with("{class_level}", () -> classLevel).with("{class_points}", () -> classPoints).with("{class_health}", () -> classHealth)
							.with("{class_mana}", () -> classMana).with("{skill_level}", () -> skillLevel).with("{skill_points}", () -> skillPoints)); // placeholder
																																						// containers
																																						// uses
																																						// the
																																						// replacer's
																																						// settings,
																																						// so
																																						// use
																																						// replacer
																																						// because
																																						// of
																																						// quest
																																						// variables
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
