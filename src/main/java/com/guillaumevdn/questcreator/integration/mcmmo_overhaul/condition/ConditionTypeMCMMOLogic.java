package com.guillaumevdn.questcreator.integration.mcmmo_overhaul.condition;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDirectEnum;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.reflection.Reflection;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.IntegrationInstanceMCMMOOverhaul;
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
		condition.add(new ElementDirectEnum(IntegrationInstanceMCMMOOverhaul.skillClass, condition, "skill", Need.optional(),
				TextEditorQC.descriptionIntegrationMCMMOSkill));
		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription("{level}", "{xp}")));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
			return condition.directParseAndIfPresentMap("skill", replacer, (Object skill) -> {
				try {
					String skillName = ReflectionObject.of(skill).invokeMethod("name").get(); // needed in the API methods :CringeHarold:
					int skillXp = Reflection.invokeMethod("com.gmail.nossr50.api.ExperienceAPI", "getXP", null, player, skillName).get();
					int skillLevel = Reflection.invokeMethod("com.gmail.nossr50.api.ExperienceAPI", "getLevel", null, player, skillName).get();

					WorkerQC.inst().logSpam(fromQuest, null, player,
							() -> ">>>> expecting logic '" + logic + "'" + ", skill " + skill + ", skillXp " + skillXp + ", skillLevel " + skillLevel);

					return LogicUtils.match(logic,
							replacer.cloneReplacer().formatNumbers(false).with("{skill_xp}", () -> skillXp).with("{skill_level}", () -> skillLevel)); // placeholder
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

				} catch (Throwable exception) {
					if (!Reflection.stackTraceContainsIgnoreCase(exception, "McMMOPlayerNotFoundException")) { // happens on load, just ignore
						QuestCreator.inst().getMainLogger().error("Couldn't affect mcMMO overhaul", exception);
					}
					return false;
				}
			}).orElse(false);
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
