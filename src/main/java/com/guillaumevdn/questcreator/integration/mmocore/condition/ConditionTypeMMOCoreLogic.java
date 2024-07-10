package com.guillaumevdn.questcreator.integration.mmocore.condition;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCoreClass;
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCorePlayerAttribute;
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCoreProfession;
import com.guillaumevdn.questcreator.integration.mmocore.element.ElementMMOCoreSkill;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

import net.Indyuce.mmocore.api.player.PlayerData;
import net.Indyuce.mmocore.api.player.attribute.PlayerAttribute;
import net.Indyuce.mmocore.api.player.profess.PlayerClass;
import net.Indyuce.mmocore.api.player.profess.SavedClassInformation;
import net.Indyuce.mmocore.experience.Profession;
import net.Indyuce.mmocore.skill.RegisteredSkill;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeMMOCoreLogic extends ConditionType {

	public ConditionTypeMMOCoreLogic(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementMMOCoreClass(condition, "class", Need.optional(), TextEditorQC.descriptionIntegrationMMOCoreClass));
		condition.add(new ElementMMOCoreSkill(condition, "skill", Need.optional(), TextEditorQC.descriptionIntegrationMMOCoreSkill));
		condition.add(new ElementMMOCoreProfession(condition, "profession", Need.optional(), TextEditorQC.descriptionIntegrationMMOCoreProfession));
		condition.add(new ElementMMOCorePlayerAttribute(condition, "attribute", Need.optional(), TextEditorQC.descriptionIntegrationMMOCorePlayerAttribute));
		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription("{class_id}", "{class_xp}",
				"{class_level}", "{class_skill_points}", "{skill_level}", "{profession_xp}", "{profession_level}", "{attribute_value}")));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
			PlayerClass clazz = condition.directParseOrNull("class", replacer);
			RegisteredSkill skill = condition.directParseOrNull("skill", replacer);

			Profession profession = condition.directParseOrNull("profession", replacer);
			PlayerAttribute attribute = condition.directParseOrNull("attribute", replacer);

			PlayerData data = PlayerData.get(player);
			SavedClassInformation classInfo = clazz != null ? data.getClassInfo(clazz) : null; // if null, use main data

			String playerClassId = data.getProfess() == null ? "null" : data.getProfess().getId();
			double classXP = classInfo == null ? data.getExperience() : classInfo.getExperience();
			int classLevel = classInfo == null ? data.getLevel() : classInfo.getLevel();
			int classSkillPoints = classInfo == null ? data.getSkillPoints() : classInfo.getSkillPoints();
			int skillLevel = skill == null ? 0 : (classInfo == null ? data.getSkillLevel(skill) : classInfo.getSkillLevel(skill));
			double professionXP = profession == null ? 0d : data.getCollectionSkills().getExperience(profession);
			int professionLevel = profession == null ? 0 : data.getCollectionSkills().getLevel(profession);
			int attributeValue = attribute == null ? 0
					: (classInfo != null ? classInfo.getAttributeLevel(attribute) : data.getAttributes().getAttribute(attribute));

			String savedClasses = "/";
			for (String key : data.getSavedClasses()) {
				SavedClassInformation inf = data.getClassInfo(key);
				savedClasses += key + ", " + inf.getLevel() + ", " + inf.getExperience() + "/";
			}

			final String savedClassesF = savedClasses;
			WorkerQC.inst().logSpam(fromQuest, null, player,
					() -> ">>>> expecting logic '" + logic + "'" + ", playerClassId " + playerClassId + ", class " + (clazz == null ? "null" : clazz.getId())
							+ ", classInfo " + classInfo + ", saved classes " + savedClassesF + ", skill "
							+ (skill == null ? "null" : skill.getHandler().getId()) + ", classXp " + classXP + ", classLevel " + classLevel
							+ ", classSkillPoints " + classSkillPoints + ", skillLevel " + skillLevel + ", professionXP " + professionXP + ", professionLevel "
							+ professionLevel + ", attributeValue " + attributeValue);

			return LogicUtils.match(logic,
					replacer.cloneReplacer().formatNumbers(false).with("{class_id}", () -> playerClassId).with("{class_xp}", () -> classXP)
							.with("{class_level}", () -> classLevel).with("{class_skill_points}", () -> classSkillPoints)
							.with("{skill_level}", () -> skillLevel).with("{profession_xp}", () -> professionXP)
							.with("{profession_level}", () -> professionLevel).with("{attribute_value}", () -> attributeValue)); // placeholder containers uses
																																	// the replacer's settings,
																																	// so use replacer because
																																	// of quest variables
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
