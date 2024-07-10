package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentOfflinePlayer;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPairEnumDouble;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.object.Operation;
import com.guillaumevdn.gcore.lib.statistic.Statistic;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.lib.command.ArgumentPointsCategory;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.statistic.StatisticsQC;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorPoints extends Subcommand {

	private ArgumentOfflinePlayer argumentTarget = addArgumentOfflinePlayer(NeedType.REQUIRED, false, PermissionQC.inst().questcreatorCommandPointsOthers,
			TextGeneric.commandParameterUsageTarget, true);
	private ArgumentPointsCategory argumentCategory = addArgument(
			new ArgumentPointsCategory(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsagePointsCategory));
	private ArgumentPairEnumDouble<Operation> argumentOperation = addArgument(new ArgumentPairEnumDouble<>(NeedType.OPTIONAL, false,
			PermissionQC.inst().questcreatorCommandPointsModify, TextGeneric.commandParameterUsageOperation, Operation.class));
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorPoints() {
		super(false, PermissionQC.inst().questcreatorCommandPoints, TextQC.commandDescriptionQuestcreatorPoints, ConfigQC.commandsAliasesPoints);
	}

	@Override
	public void perform(CommandCall call) {
		OfflinePlayer target = argumentTarget.get(call);
		Pair<Operation, Double> operation = argumentOperation.get(call);
		boolean silent = parameterSilent.has(call);
		PointsCategory category = argumentCategory.get(call);

		// has category
		if (category != null) {
			Statistic statistic = StatisticsQC.points(category);
			// operate
			if (operation != null) {
				QuestCreator.inst().operateAsync(() -> { // operate async, so stat lock will be effective since we'll already be in an async thread so
															// everything will be done instantly
					statistic.lock(target.getUniqueId(), () -> {
						BoardStatistics.inst().fetchValue(statistic, target.getUniqueId(), value -> {
							double result = operation.getA().apply(value, operation.getB());
							BoardStatistics.inst().putValue(statistic, target.getUniqueId(), result, null, target.isOnline());
							TextQC.messageCommandQuestcreatorPointsOperate.replace("{points}", () -> result).replace("{amount}", () -> result)
									.replace("{plural}", () -> StringUtils.pluralize((int) result)).replace("{category}", () -> category.getName())
									.send(target, call.getSender(), silent);
						}, () -> 0d, false, true);
					});
				});
			}
			// display
			else {
				display(category, statistic, target, call);
			}
		}
		// no category
		else {
			// display all categories
			ConfigQC.pointsCategories.values().forEach(cat -> display(cat, StatisticsQC.points(cat), target, call));
		}
	}

	private static void display(PointsCategory category, Statistic statistic, OfflinePlayer target, CommandCall call) {
		BoardStatistics.inst().fetchValue(statistic, target.getUniqueId(), value -> {
			TextQC.messageCommandQuestcreatorPoints.replace("{points}", () -> value).replace("{plural}", () -> StringUtils.pluralize(value.intValue()))
					.replace("{category}", () -> category.getName()).send(call.getSender());
		}, () -> 0d, false, true);
	}

}
