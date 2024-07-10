package com.guillaumevdn.questcreator.lib.object.type.server.logic;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.exception.CalculationError;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.statistic.Statistic;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.element.basic.ElementPointsCategory;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.guillaumevdn.questcreator.lib.statistic.StatisticsQC;

/**
 * @author GuillaumeVDN
 */
public class TypeServerLogicPoints extends QuestObjectTypeTimerAction {

	public TypeServerLogicPoints(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.ASYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementPointsCategory(object, "category", Need.required(), TextEditorQC.descriptionObjectTypeServerLogicPointsCategory));
		object.addString("value_formula", Need.required(), TextEditorQC.descriptionObjectTypeGenericServerLogicValueFormula);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("value_formula", "category", call, (String formula, PointsCategory category) -> {
			logic(players, formula, category, call.getQuest(), call);
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("value_formula", "category", replacer, (String formula, PointsCategory category) -> {
			logic(players.stream().map(Player::getUniqueId).collect(Collectors.toList()), formula, category, fromQuest, replacer);
		});
	}

	private void logic(List<UUID> players, String formula, PointsCategory category, AbstractQuest fromQuest, Replacer replacer) {
		QuestCreator.inst().operateAsync(() -> { // operate async, so stat lock will be effective since we'll already be in an async thread so everything will
													// be done instantly
			Statistic stat = StatisticsQC.points(category);
			players.forEach(player -> {
				stat.lock(player, () -> {
					BoardStatistics.inst().fetchValue(stat, player, value -> set(stat, formula, player, value, fromQuest, replacer), () -> 0d, false, true);
				});
			});
		});
	}

	private void set(Statistic stat, String formula, UUID player, double value, AbstractQuest fromQuest, Replacer replacer) {
		String parsedFormula = replacer.cloneReplacer().with("{value}", () -> new BigDecimal(value).toPlainString()).parse(formula);
		try {
			double newValue = NumberUtils.round(NumberUtils.calculateExpression(parsedFormula), 3);
			WorkerQC.inst().logSpam(fromQuest, null, null,
					() -> ">>>> parsed formula is '" + parsedFormula + "', current value is " + value + ", new value is " + newValue);
			LogUtils.log(LogType.OBJECT_SERVER_LOGIC_POINTS, player, fromQuest,
					"parsed formula is '" + parsedFormula + "', current value is " + value + ", new value is " + newValue);
			BoardStatistics.inst().putValue(stat, player, newValue, null, true);
		} catch (CalculationError exception) {
			QuestCreator.inst().getMainLogger().error("Couldn't calculate expression '" + parsedFormula + "' in object " + getId());
		}
	}

}
