//package com.guillaumevdn.questcreator.integration.quantumrpg.condition;
//
//import org.bukkit.entity.Player;
//
//import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
//import com.guillaumevdn.gcore.lib.element.struct.Need;
//import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
//import com.guillaumevdn.gcore.lib.logic.LogicUtils;
//import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
//import com.guillaumevdn.questcreator.TextEditorQC;
//import com.guillaumevdn.questcreator.WorkerQC;
//import com.guillaumevdn.questcreator.integration.quantumrpg.element.ElementQuantumRPGClass;
//import com.guillaumevdn.questcreator.integration.quantumrpg.element.ElementQuantumRPGClassAttribute;
//import com.guillaumevdn.questcreator.lib.condition.ConditionType;
//import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
//import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
//import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
//
//import su.nightexpress.quantumrpg.QuantumRPG;
//import su.nightexpress.quantumrpg.modules.list.classes.api.RPGClass;
//import su.nightexpress.quantumrpg.modules.list.classes.api.UserClassData;
//import su.nightexpress.quantumrpg.modules.list.classes.objects.ClassAttributeType;
//
///**
// * @author GuillaumeVDN
// */
//public class ConditionTypeQuantumRPGLogic extends ConditionType {
//
//	public ConditionTypeQuantumRPGLogic(String id) {
//		super(id, CommonMats.COMMAND_BLOCK);
//	}
//
//	// ----- elements
//	@Override
//	protected void doFillTypeSpecificElements(ElementCondition condition) {
//		super.doFillTypeSpecificElements(condition);
//		condition.add(new ElementQuantumRPGClass(condition, "class", Need.optional(), TextEditorQC.descriptionIntegrationQuantumRPGClass));
//		condition.add(new ElementQuantumRPGClassAttribute(condition, "attribute", Need.optional(), TextEditorQC.descriptionIntegrationQuantumRPGClassAttribute));
//		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription("{class_id}", "{class_xp}", "{class_level}", "{class_skill_points}", "{attribute}")));
//	}
//
//	// ----- match
//	@Override
//	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
//		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
//			RPGClass rpgClass = condition.directParseOrNull("class", replacer);
//			ClassAttributeType attribute = condition.directParseOrNull("attribute", replacer);
//
//			UserClassData userClass = QuantumRPG.getInstance().getData().getUser(player).getActiveProfile().getClassData();
//			String classId = userClass.getClassId();
//			int classXp = rpgClass != null && !rpgClass.getId().equals(userClass.getClassId()) ? 0 : userClass.getExp();
//			int classLevel = rpgClass != null && !rpgClass.getId().equals(userClass.getClassId()) ? 0 : userClass.getLevel();
//			int classSkillPoints = rpgClass != null && !rpgClass.getId().equals(userClass.getClassId()) ? 0 : userClass.getSkillPoints();
//			double attributeAmount = attribute == null ? 0d : userClass.getAttribute(attribute);
//
//			WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> expecting logic '" + logic + "'"
//					+ ", class " + (rpgClass == null ? "null" : rpgClass.getId()) + "', attribute " + (attribute == null ? "null" : attribute.name())
//					+ ", classId " + classId + ", classXp " + classXp + ", classLevel " + classLevel + ", classSkillPoints " + classSkillPoints + ", attributeAmount " + attributeAmount);
//
//			return LogicUtils.match(logic, replacer.cloneReplacer().formatNumbers(false)
//					.with("{class_id}", () -> classId)
//					.with("{class_xp}", () -> classXp)
//					.with("{class_level}", () -> classLevel)
//					.with("{class_skill_points}", () -> classSkillPoints)
//					.with("{attribute}", () -> attributeAmount)
//					); // placeholder containers uses the replacer's settings, so use replacer because of quest variables
//		}).orElse(false);
//	}
//
//	// ----- take
//	@Override
//	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
//		return false;
//	}
//
//}
