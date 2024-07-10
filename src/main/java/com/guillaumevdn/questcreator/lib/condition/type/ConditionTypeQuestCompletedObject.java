package com.guillaumevdn.questcreator.lib.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranchReference;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.model.ElementModelReference;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectReference;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestEndTypeList;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeQuestCompletedObject extends ConditionType {

	public ConditionTypeQuestCompletedObject(String id) {
		super(id, CommonMats.RAIL);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		ElementModelReference model = condition
				.add(new ElementModelReference(condition, "model", Need.required(), TextEditorQC.descriptionConditionQuestCompletedModel));
		ElementBranchReference branch = condition
				.add(new ElementBranchReference(condition, model, "branch", Need.required(), TextEditorQC.descriptionConditionQuestCompletedObjectBranch));
		condition.add(
				new ElementQuestObjectReference(condition, branch, "object", Need.required(), TextEditorQC.descriptionConditionQuestCompletedObjectObject));
		condition.addBoolean("check_active", Need.optional(true), TextEditorQC.descriptionConditionQuestCompletedObjectCheckActive);
		condition.add(new ElementQuestEndTypeList(condition, "end_types", Need.optional(CollectionUtils.asList(QuestEndType.SUCCESS)),
				TextEditorQC.descriptionConditionQuestCompletedEndTypes));
		condition.addDuration("in_time", Need.optional(), null, null, TextEditorQC.descriptionConditionQuestCompletedInTime);
		condition.addInteger("amount", Need.optional(1), 1, TextEditorQC.descriptionConditionQuestCompletedAmount);
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition
				.directParseAndIfPresentMap("model", "branch", "object", replacer, (ElementModel model, ElementBranch branch, QuestObjectNode object) -> {
					// check active
					if (condition.directParseOrElse("check_active", replacer, false)) {
						UserQC user = UserQC.cachedOrNull(player);
						Quest quest = user.getCachedActiveQuest(model.getId());
						if (quest != null && quest.getPath().contains(branch.getId(), object.getId(), null)) {
							return true;
						}
					}
					// check history
					return condition.directParseAndIfPresentMap("end_types", "amount", replacer, (List<QuestEndType> endTypes, Integer amount) -> {
						long underMillis = condition.getElement("in_time").orNull().readContains() ? -1L
								: condition.directParseOrElse("in_time", replacer, -1L);
						UserQC user = UserQC.cachedOrNull(player);
						if (user == null) {
							return false;
						}
						List<QuestHistoryElement> elements = user.getQuestHistory().getElements(model.getId(), endTypes, underMillis);
						for (QuestHistoryElement element : elements) {
							if (element.containsFollowedPath(branch.getId(), object.getId(), null)) {
								return true;
							}
						}
						return false;
					}).orElse(false);
				}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
