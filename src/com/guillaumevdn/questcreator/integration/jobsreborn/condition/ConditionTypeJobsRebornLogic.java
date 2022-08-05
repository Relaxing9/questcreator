package com.guillaumevdn.questcreator.integration.jobsreborn.condition;

import org.bukkit.entity.Player;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;
import com.gamingmesh.jobs.container.JobProgression;
import com.gamingmesh.jobs.container.JobsPlayer;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.jobsreborn.element.ElementJobsRebornJob;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeJobsRebornLogic extends ConditionType {

	public ConditionTypeJobsRebornLogic(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementJobsRebornJob(condition, "job", Need.optional(), TextEditorQC.descriptionIntegrationJobsRebornJob));
		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription("{total_levels}", "{job_xp}", "{job_level}")));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
			Job job = condition.directParseOrNull("job", replacer);

			JobsPlayer data = Jobs.getPlayerManager().getJobsPlayer(player);
			JobProgression prog = job == null ? null : data.getJobProgression(job);
			int totalLevels = data.getTotalLevels();
			double jobXp = prog == null ? 0d : prog.getExperience();
			int jobLevel = prog == null ? 0 : prog.getLevel();

			WorkerQC.inst().logSpam(null, null, player, () -> ">>>> expecting logic '" + logic + "'"
					+ ", job " + (job == null ? "null" : job.getName())
					+ ", totalLevels " + totalLevels + ", jobXp " + jobXp + ", jobLevel " + jobLevel);

			return LogicUtils.match(logic, replacer.cloneReplacer().formatNumbers(false)
					.with("{total_levels}", () -> totalLevels)
					.with("{job_xp}", () -> jobXp)
					.with("{job_level}", () -> jobLevel)
					); // placeholder containers uses the replacer's settings, so use replacer because of quest variables
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
