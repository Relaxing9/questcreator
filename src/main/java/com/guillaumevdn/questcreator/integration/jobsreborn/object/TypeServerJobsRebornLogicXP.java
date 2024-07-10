package com.guillaumevdn.questcreator.integration.jobsreborn.object;

import java.math.BigDecimal;
import java.util.List;

import org.bukkit.entity.Player;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;
import com.gamingmesh.jobs.container.JobProgression;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.jobsreborn.element.ElementJobsRebornJob;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class TypeServerJobsRebornLogicXP extends QuestObjectTypeTimerAction {

	public TypeServerJobsRebornLogicXP(String id) {
		super(id, CommonMats.EXPERIENCE_BOTTLE, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementJobsRebornJob(object, "job", Need.optional(), TextEditorQC.descriptionIntegrationJobsRebornJob));
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("job", replacer, (Job job) -> {
			object.directParseAndIfPresentDo("value_formula", replacer, (String formula) -> {
				players.forEach(player -> {
					JobProgression prog = Jobs.getPlayerManager().getJobsPlayer(player).getJobProgression(job);
					if (prog == null) { // "not following job" ? #1705
						return;
					}
					double current = prog.getExperience();
					String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(current).toPlainString()).parse(formula);
					try {
						double newValue = NumberUtils.round(NumberUtils.calculateExpression(parsedFormula), 3);
						WorkerQC.inst().logSpam(fromQuest, null, null,
								() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + current + ", new value is " + newValue);
						prog.setExperience(newValue > 0d ? newValue : 0d);
					} catch (CalculationError exception) {
						QuestCreator.inst().getMainLogger().error("Couldn't calculate expression '" + parsedFormula + "' in object " + getId());
					}
				});
			});
		});
	}

}
