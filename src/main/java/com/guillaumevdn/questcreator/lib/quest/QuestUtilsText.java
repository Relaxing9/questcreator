package com.guillaumevdn.questcreator.lib.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Triple;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.BranchTypes;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.ObjectTypeDistance;
import com.guillaumevdn.questcreator.lib.object.type.ObjectTypeTime;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeDelegate;
import com.guillaumevdn.questcreator.lib.object.type.special.TypeGroup;

/**
 * @author GuillaumeVDN
 */
public final class QuestUtilsText {

	// ------------------------------------------------------------------------------------------------------------------------------------------------------
	// BRANCHES
	// ------------------------------------------------------------------------------------------------------------------------------------------------------

	public static List<String> buildBranchesProgression(DetailedProgressionMode mode, boolean admin, Quest quest) {
		// not active
		List<String> result = new ArrayList<>();
		if (!quest.getState().isRunning()) {
			return result;
		}
		// build progression
		quest.iterateBranches((__, branch) -> {
			// branch isn't visible
			ElementBranch branchElement = quest.getModelBranch(branch.getBranchId());
			if (!admin && branchElement.getType().equals(BranchTypes.inst().SECRET)) {
				return;
			}

			// branch name
			String branchName = branchElement.getElementAs("display_name", ElementString.class).parse(quest).orNull();
			if (branchName != null || admin) {
				result.addAll(mode.getTextProgressionBranch().replace("{name}", () -> branchName != null ? branchName : branchElement.getId()).parseLines());
			} else {
				result.addAll(mode.getTextProgressionBranchNoName().parseLines());
			}

			// delegate
			ElementQuestObject branchObject = (ElementQuestObject) branch.getObject(quest);
			QuestObjectTypeDelegate delegate = ObjectUtils.castOrNull(branchObject.getType(), QuestObjectTypeDelegate.class);
			if (delegate != null) {
				// header
				List<String> objectiveDetail;
				if (mode.useVerboseObjectiveDetail()) {
					objectiveDetail = branchObject.getObjectiveDetailVerbose().parse(Replacer.GENERIC.silenceMathErrors(true)).orElseOptional(
							branchObject.getObjectiveDetail().parse(Replacer.GENERIC.silenceMathErrors(true)).ifPresentMap(s -> CollectionUtils.asList(s)))
							.orNull();
				} else {
					objectiveDetail = branchObject.getObjectiveDetail().parse(Replacer.GENERIC.silenceMathErrors(true))
							.ifPresentMap(s -> CollectionUtils.asList(s)).orNull();
				}
				if (objectiveDetail != null) {
					result.addAll(quest.cloneReplacer()
							.replaceCustom("buildObjectiveDetailedProgression " + branch.getBranchId() + "/" + branchObject.getId(), placeholder -> {
								return parseObjectivePlaceholders(mode, placeholder.substring(1, placeholder.length() - 1), quest, branch, branchObject,
										branch.createMergedProgression().createMergedPart(), true);
							}).parse(objectiveDetail));
				} else {
					String branchObjectName = branchObject.parseName(mode.useVerboseNames(), quest).orElse(admin ? branchObject.getId() : null);
					if (branchObjectName == null) {
						result.addAll(mode.getTextObjectDelegateHeaderNoName().parseLines());
					} else {
						result.addAll(mode.getTextObjectDelegateHeader()
								.replace("{name}", () -> branchObjectName != null ? branchObjectName : branch.getObjectId()).parseLines());
					}
				}

				// delegates
				boolean skipCompleted = delegate instanceof TypeGroup && ConfigQC.detailedProgressionNoGroupCompleted;
				delegate.parseDelegates(branchObject).forEach(object -> {
					ObjectProgression progression = branch.getObjectProgression(object.getId());
					if (!skipCompleted || !progression.isComplete()) {
						result.addAll(QuestUtilsText.buildObjectProgression(mode, admin, quest, branch, (ElementQuestObject) object));
					}
				});
			}
			// other object
			else {
				result.addAll(QuestUtilsText.buildObjectProgression(mode, admin, quest, branch, branchObject));
			}
		});
		return result;
	}

	// ------------------------------------------------------------------------------------------------------------------------------------------------------
	// OBJECTS
	// ------------------------------------------------------------------------------------------------------------------------------------------------------

	public static List<String> buildObjectProgression(DetailedProgressionMode mode, boolean admin, Quest quest, Branch branch, ElementQuestObject object) {
		boolean isDelegate = !branch.getObjectId().equals(object.getId());
		ObjectProgression progression = isDelegate ? branch.getObjectProgression(object.getId()) : branch.createMergedProgression();

		// Bukkit.getLogger().info("[debug WarnD] --- buildObjectProgression");
		// Bukkit.getLogger().info("[debug WarnD] parsing object progression, mode " + mode + ", delegate " + isDelegate + ",
		// prog " + progression);

		// has objective detail
		// - do NOT use quest to parse here, otherwise it'll overflow ; parse generic
		List<String> objectiveDetail;
		if (mode.useVerboseObjectiveDetail()) {
			objectiveDetail = object.getObjectiveDetailVerbose().parse(Replacer.GENERIC.silenceMathErrors(true))
					.orElseOptional(object.getObjectiveDetail().parse(Replacer.GENERIC.silenceMathErrors(true)).ifPresentMap(s -> CollectionUtils.asList(s)))
					.orNull();
		} else {
			objectiveDetail = object.getObjectiveDetail().parse(Replacer.GENERIC.silenceMathErrors(true)).ifPresentMap(s -> CollectionUtils.asList(s)).orNull();
		}
		if (objectiveDetail != null) {
			// Bukkit.getLogger().info("[debug WarnD] >>>>>");

			List<String> lines = quest.cloneReplacer()
					.replaceCustom("buildObjectiveDetailedProgression " + branch.getBranchId() + "/" + object.getId(), placeholder -> {
						return parseObjectivePlaceholders(mode, placeholder.substring(1, placeholder.length() - 1), quest, branch, object,
								progression.createMergedPart(), true);
					}).parse(objectiveDetail);

			// Bukkit.getLogger().info("[debug WarnD] <<<<< obj detail was " + objectiveDetail + ", parsed lines " + lines);

			return StringUtils.splitLongText(lines, ConfigQC.startSplittingDetailedProgressionName);
		}

		// no objective detail ; use merged progression for said object
		String name = object.parseName(mode.useVerboseNames(), quest).orNull();

		Text text;
		double distance = -1d; // not null otherwise it bugs in string replacer
		long time = -1L; // not null otherwise it bugs in string replacer

		// no name
		if (name == null && !admin) {
			text = isDelegate ? (progression.isComplete() ? mode.getTextObjectDelegateNoNameCompleted() : mode.getTextObjectDelegateNoName())
					: mode.getTextObjectNoName();
		}
		// no detail (before anything else : isNoDetail is used by other special types to indicate that progression shouldn't be
		// displayed)
		else if (object.getType().isNoDetail(branch, object, quest)) {
			text = isDelegate ? (progression.isComplete() ? mode.getTextObjectDelegateNoDetail() : mode.getTextObjectDelegateNoDetail())
					: mode.getTextObjectNoDetail();
		}
		// distance
		else if (ObjectUtils.instanceOf(object.getType(), ObjectTypeDistance.class)) {
			List<UUID> players = object.getMatchingActors(quest, branch);
			Double d = ((ObjectTypeDistance) object.getType()).getRemainingDistance(quest, branch, object, progression.createMergedPart(), players,
					PlayerUtils.getOnline(players));
			distance = d != null ? d : -1d;
			if (distance > 0d) {
				text = isDelegate ? (progression.isComplete() ? mode.getTextObjectDelegateDistance() : mode.getTextObjectDelegateDistance())
						: mode.getTextObjectDistance();
			} else { // if distance is not present, use the no detail text
				text = isDelegate ? (progression.isComplete() ? mode.getTextObjectDelegateNoDetail() : mode.getTextObjectDelegateNoDetail())
						: mode.getTextObjectNoDetail();
			}
		}
		// time
		else if (ObjectUtils.instanceOf(object.getType(), ObjectTypeTime.class)) {
			List<UUID> players = object.getMatchingActors(quest, branch);
			Long t = ((ObjectTypeTime) object.getType()).getRemainingTimeTicks(quest, branch, object, progression.createMergedPart(), players,
					PlayerUtils.getOnline(players));
			time = t != null ? t : -1L;
			if (time > 0d) {
				text = isDelegate ? (progression.isComplete() ? mode.getTextObjectDelegateTime() : mode.getTextObjectDelegateTime()) : mode.getTextObjectTime();
			} else { // if time is not present, use the no detail text
				text = isDelegate ? (progression.isComplete() ? mode.getTextObjectDelegateNoDetail() : mode.getTextObjectDelegateNoDetail())
						: mode.getTextObjectNoDetail();
			}
		}
		// other
		else {
			text = isDelegate ? (progression.isComplete() ? mode.getTextObjectDelegate() : mode.getTextObjectDelegate()) : mode.getTextObject();
		}

		// parse
		final double distanceF = distance;
		final long timeF = time;
		List<String> lines = text.replace("{distance}", () -> distanceF).replace("{time}", () -> StringUtils.formatDurationTicks(timeF, false))
				.replace("{progression}", () -> progression.getCurrentTotal()).replace("{goal}", () -> progression.getGoalTotal())
				.replace("{progression_percentage}", () -> progression.getTotalRatio() * 100d)
				.replace("{name}", () -> name != null ? name : ConfigGCore.unknownPlaceholderResult).parseLines();

		// Bukkit.getLogger().info("[debug WarnD] test is " + text + " / " + text.getCurrentLines() + ", lines " + lines);

		return StringUtils.splitLongText(lines, ConfigQC.startSplittingDetailedProgressionName);
	}

	// ------------------------------------------------------------------------------------------------------------------------------------------------------
	// PLACEHOLDERS
	// ------------------------------------------------------------------------------------------------------------------------------------------------------

	public static Object parseObjectivePlaceholders(DetailedProgressionMode mode, String noBracketPlaceholder, Quest quest, boolean comeFromDetailedObjective) {

		// Bukkit.getLogger().info("[debug WarnD] --- parseObjectivePlaceholders 1");
		// Bukkit.getLogger().info("[debug WarnD] must parse " + noBracketPlaceholder + ", mode " + mode + ",
		// comeFromDetailedObjective " + comeFromDetailedObjective);

		noBracketPlaceholder = noBracketPlaceholder.toLowerCase().trim();
		if (!noBracketPlaceholder.startsWith("objective")) { // make sure it's an accepted placeholder, but don't modify it here, it's parsed below
			return null;
		}

		// find data
		Triple<Branch, ElementQuestObject, RWDoublePair> data;
		int index = noBracketPlaceholder.indexOf(':');
		if ((data = parseDataFromPlaceholderParams(mode, index == -1 ? "" : noBracketPlaceholder.substring(index), quest)) == null) {
			// Bukkit.getLogger().info("[debug WarnD] got null data " + data + " but not found");
			return ConfigGCore.unknownPlaceholderResult;
		}
		if (index != -1) {
			noBracketPlaceholder = noBracketPlaceholder.substring(0, index);
		}
		// Bukkit.getLogger().info("[debug WarnD] got data " + data + ", noBracketPlaceholder " + noBracketPlaceholder);

		// parse placeholder
		return parseObjectivePlaceholders(mode, noBracketPlaceholder, quest, data.getA(), data.getB(), data.getC(), comeFromDetailedObjective);
	}

	public static Object parseObjectivePlaceholders(DetailedProgressionMode mode, String noBracketPlaceholder, Quest quest, Branch branch,
			ElementQuestObject object, RWDoublePair progression, boolean comeFromDetailedObjective) {
		// Bukkit.getLogger().info("[debug WarnD] --- parseObjectivePlaceholders 2");
		// Bukkit.getLogger().info("[debug WarnD] must parse " + noBracketPlaceholder + ", mode " + mode + ",
		// comeFromDetailedObjective " + comeFromDetailedObjective + ", obj " + object + ", prog " + progression);

		noBracketPlaceholder = noBracketPlaceholder.toLowerCase().trim();
		if (!noBracketPlaceholder.startsWith("objective")) {
			return null;
		}
		if (noBracketPlaceholder.contains(":")) { // if the placeholder contains ":", it means we want to manually select which data to take, so do that
			return parseObjectivePlaceholders(mode, noBracketPlaceholder, quest, comeFromDetailedObjective);
		}

		// parse with the data we have
		noBracketPlaceholder = noBracketPlaceholder.substring("objective".length());
		if (!noBracketPlaceholder.isEmpty() && noBracketPlaceholder.charAt(0) == '_') {
			noBracketPlaceholder = noBracketPlaceholder.substring(1);
		}

		// Bukkit.getLogger().info("[debug WarnD] before choice " + noBracketPlaceholder);

		if (noBracketPlaceholder.toLowerCase().equals("progression_percentage")) {
			return progression.getA() / progression.getB() * 100d;
		} else if (noBracketPlaceholder.toLowerCase().equals("progression")) {
			return progression.getA();
		} else if (noBracketPlaceholder.toLowerCase().equals("goal")) {
			return progression.getB();
		} else if (noBracketPlaceholder.toLowerCase().equals("distance")) {
			ObjectTypeDistance dist = ObjectUtils.castOrNull(object.getType(), ObjectTypeDistance.class);
			return dist == null ? -1 : dist.getRemainingDistance(quest, branch, object, progression, quest.getPlayers(), quest.getOnlinePlayers());
		} else if (noBracketPlaceholder.toLowerCase().equals("time")) {
			ObjectTypeTime dist = ObjectUtils.castOrNull(object.getType(), ObjectTypeTime.class);
			return dist == null ? -1 : dist.getRemainingTimeTicks(quest, branch, object, progression, quest.getPlayers(), quest.getOnlinePlayers());
		} else if (noBracketPlaceholder.toLowerCase().equals("name")) {
			return object.parseName(mode.useVerboseNames(), quest).orNull();
		} else { // just objective
			if (comeFromDetailedObjective) {
				return "&r[can't use {&fobje&rctiv&fe} here]";
			}
			return buildObjectProgression(mode, false, quest, branch, object).stream().findFirst().orElse(ConfigGCore.unknownPlaceholderResult);
		}
	}

	private static Triple<Branch, ElementQuestObject, RWDoublePair> parseDataFromPlaceholderParams(DetailedProgressionMode mode, String rawParams,
			Quest quest) { // [:branchId][:objectId][:partId]
		// find params
		if (!rawParams.isEmpty() && rawParams.charAt(0) == ':') {
			rawParams = rawParams.substring(1);
		}
		List<String> params = rawParams.isEmpty() ? new ArrayList<>() : CollectionUtils.asList(rawParams.split("\\:"));

		if (params.size() > 3) {
			return null;
		}

		// find branch
		Branch b = getParam(params, param -> quest.getBranch(param)).orNull();
		if (b == null) {
			if (params.size() == 3) {
				return null; // incorrect branch ; don't display anything to avoid confusion
			}
			if ((b = quest.getBranches(true, false).stream().findFirst().orElse(null)) == null) {
				return null; // couldn't find a branch at all
			}
		}
		Branch branch = b;

		// find object
		// - at this point, we have at most two params
		String objectId = getParam(params, param -> branch.getObjectProgression(param) == null ? null : param).orNull();
		if (objectId == null && params.size() == 2) {
			return null; // incorrect object ; don't display anything to avoid confusion
		}
		ElementQuestObject object = objectId == null ? (ElementQuestObject) branch.getObject(quest)
				: quest.getModelBranchObject(branch.getBranchId(), objectId).getActualValue();

		// find progression to use
		// - at this point, we have at most 1 param
		ObjectProgression progression = objectId != null ? branch.getObjectProgression(objectId) : branch.createMergedProgression();
		RWDoublePair part = getParam(params, param -> progression.getPart(param)).orNull();
		if (part == null) {
			if (params.size() == 1) {
				return null; // incorrect part ; don't display merged to avoid confusion
			}
			part = progression.createMergedPart();
		}

		// done
		return Triple.of(branch, object, part);
	}

	private static <T> Optional<T> getParam(List<String> params, Function<String, T> getter) {
		for (int i = 0; i < params.size(); ++i) {
			T t = getter.apply(params.get(i));
			if (t != null) {
				params.remove(i);
				return Optional.of(t);
			}
		}
		return Optional.empty();
	}

}
