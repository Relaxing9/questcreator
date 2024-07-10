package com.guillaumevdn.questcreator.integration.mcmmo.condition;

import org.bukkit.entity.Player;

import com.gmail.nossr50.api.ExperienceAPI;
import com.gmail.nossr50.datatypes.skills.SkillType;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mcmmo.element.ElementMCMMOSkill;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeMCMMOLogic extends ConditionType {

	public ConditionTypeMCMMOLogic(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementMCMMOSkill(condition, "skill", Need.optional(), TextEditorQC.descriptionIntegrationMCMMOSkill));
		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription("{skill_level}", "{skill_xp}")));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
			return condition.directParseAndIfPresentMap("skill", replacer, (SkillType skill) -> {

				int skillXp = ExperienceAPI.getXP(player, skill.name() /* bruh */);
				int skillLevel = ExperienceAPI.getLevel(player, skill.name() /* bruh */);

				WorkerQC.inst().logSpam(fromQuest, null, player,
						() -> ">>>> expecting logic '" + logic + "'" + ", skill " + skill.name() + ", skillXp " + skillXp + ", skillLevel " + skillLevel);

				return LogicUtils.match(logic,
						replacer.cloneReplacer().formatNumbers(false).with("{skill_xp}", () -> skillXp).with("{skill_level}", () -> skillLevel)); // placeholder
																																					// containers
																																					// uses the
																																					// replacer's
																																					// settings,
																																					// so use
																																					// replacer
																																					// because
																																					// of quest
																																					// variables
			}).orElse(false);
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
