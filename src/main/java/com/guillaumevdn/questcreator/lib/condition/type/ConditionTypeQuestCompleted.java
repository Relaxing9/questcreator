package com.guillaumevdn.questcreator.lib.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.model.ElementModelReference;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestEndTypeList;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeQuestCompleted extends ConditionType {

	public ConditionTypeQuestCompleted(String id) {
		super(id, CommonMats.RAIL);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementModelReference(condition, "model", Need.optional(), TextEditorQC.descriptionConditionQuestCompletedModel));
		condition.add(new ElementQuestEndTypeList(condition, "end_types", Need.optional(CollectionUtils.asList(QuestEndType.SUCCESS)),
				TextEditorQC.descriptionConditionQuestCompletedEndTypes));
		condition.addDuration("in_time", Need.optional(), null, null, TextEditorQC.descriptionConditionQuestCompletedInTime);
		condition.addInteger("amount", Need.optional(1), 1, TextEditorQC.descriptionConditionQuestCompletedAmount);
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		ElementModel model = condition.directParseOrNull("model", replacer);
		return condition.directParseAndIfPresentMap("end_types", "amount", replacer, (List<QuestEndType> endTypes, Integer amount) -> {
			long underMillis = !condition.getElement("in_time").orNull().readContains() ? -1L : condition.directParseOrElse("in_time", replacer, -1L);
			UserQC user = UserQC.cachedOrNull(player);
			if (user == null) {
				WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> user isn't loaded");
				return false;
			}
			int userCount = user.getQuestHistory().countElements(model == null ? null : model.getId(), endTypes, underMillis);
			if (userCount < amount) {
				// WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> expected " + amount + " for end types " + endTypes + "
				// (model " + (model == null ? null : model.getId()) + ")" + " but found " + userCount);
				return false;
			}
			return true;
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return true;
	}

	@Override
	public void doTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		condition.directParseAndIfPresentDo("model", "end_types", "amount", replacer, (ElementModel model, List<QuestEndType> endTypes, Integer amount) -> {
			UserQC user = UserQC.cachedOrNull(player);
			if (user != null) {
				long underMillis = !condition.getElement("in_time").orNull().readContains() ? -1L : condition.directParseOrElse("in_time", replacer, -1L);
				user.getQuestHistory().removeElements(user, model.getId(), endTypes, underMillis, amount);
			}
		});
	}

}
