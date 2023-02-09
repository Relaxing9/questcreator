package com.guillaumevdn.questcreator.lib.condition.type;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.statistic.Statistic;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
import com.guillaumevdn.questcreator.lib.element.basic.ElementPointsCategory;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.statistic.StatisticsQC;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeLogicQuestPoints extends ConditionType {

	public ConditionTypeLogicQuestPoints(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementPointsCategory(condition, "category", Need.required(), TextEditorQC.descriptionConditionQuestPointsCategory));
		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription("{points}")));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("category", "logic", replacer, (PointsCategory category, String logic) -> {
			Statistic statistic = StatisticsQC.points(category);
			if (statistic == null) {
				WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> invalid points category");
				return false;
			}
			Double points = BoardStatistics.inst().getCachedValue(statistic, player.getUniqueId());
			WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> expecting logic '" + logic + "', points is " + (points == null ? 0d : points));
			return LogicUtils.match(logic, replacer.cloneReplacer().formatNumbers(false).with("{points}", () -> points == null ? 0d : points));
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
