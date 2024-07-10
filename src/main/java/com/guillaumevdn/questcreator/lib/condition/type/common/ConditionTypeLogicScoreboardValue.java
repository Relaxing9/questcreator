package com.guillaumevdn.questcreator.lib.condition.type.common;

import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeLogicScoreboardValue extends ConditionType {

	public ConditionTypeLogicScoreboardValue(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription("{value}")));
		condition.addString("tag_name", Need.required(), TextEditorQC.descriptionConditionLogicScoreboardValueObjectiveName);
		condition.addString("score_name", Need.required(), TextEditorQC.descriptionConditionLogicScoreboardValueScoreName);
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition
				.directParseAndIfPresentMap("logic", "objective_name", "score_name", replacer, (String logic, String objectiveName, String scoreName) -> {
					Scoreboard scoreboard = player.getScoreboard();
					Objective objective = scoreboard == null ? null : scoreboard.getObjective(objectiveName);
					Score score = objective == null ? null : objective.getScore(scoreName);
					if (score == null || !score.isScoreSet())
						return false;
					WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> expecting logic '" + logic + "', value is " + score.getScore());
					return LogicUtils.match(logic, replacer.cloneReplacer().formatNumbers(false).with("{value}", () -> score.getScore()));
				}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
