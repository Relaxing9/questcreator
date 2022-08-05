package com.guillaumevdn.questcreator.lib.condition.type;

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
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.group.ElementGroupReference;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeGroupCompleted extends ConditionType {

	public ConditionTypeGroupCompleted(String id) {
		super(id, CommonMats.RAIL);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementGroupReference(condition, "group", Need.optional(), TextEditorQC.descriptionConditionGroupCompletedGroup));
		condition.addInteger("amount", Need.optional(1), 1, TextEditorQC.descriptionConditionGroupCompletedAmount);
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		ElementGroup group = condition.directParseOrNull("group", replacer);
		return condition.directParseAndIfPresentMap("amount", replacer, (Integer amount) -> {
			UserQC user = UserQC.cachedOrNull(player);
			if (user == null) {
				WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> user isn't loaded");
				return false;
			}
			int userCount = (int) group.getQuests().parse(replacer).orEmptyList().stream()  // map group quests to their completion count, and find lowest
					.mapToInt(q -> user.getQuestHistory().countElements(q.getId(), CollectionUtils.asList(QuestEndType.SUCCESS)))
					.distinct().min().orElse(0);
			if (userCount < amount) {
				WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> expected " + amount + " (group " + (group == null ? null : group.getId()) + ")" + " but found " + userCount);
				return false;
			}
			return true;
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
