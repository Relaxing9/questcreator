package com.guillaumevdn.questcreator.integration.placeholderapi;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.statistic.Statistic;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.data.user.setting.ToggleSetting;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.quest.DetailedProgressionMode;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsText;
import com.guillaumevdn.questcreator.lib.statistic.StatisticsQC;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;

/**
 * @author GuillaumeVDN
 */
public class PlaceholderExpansionQC extends PlaceholderExpansion {

	@Override
	public String getAuthor() {
		return "GuillaumeVDN";
	}

	@Override
	public String getIdentifier() {
		return "questcreator";
	}

	@Override
	public String getVersion() {
		return "1.0.0";
	}

	@Override
	public boolean persist() {
		return true;
	}

	@Override
	public boolean canRegister() {
		return true;
	}

	@Override
	public String onPlaceholderRequest(Player player, String params) {
		// other player
		for (int last = params.length(); (last = params.lastIndexOf('_', last - 1)) != -1;) {
			Player otherPlayer = Bukkit.getPlayer(params.substring(last + 1));
			if (otherPlayer != null) {
				return parse(otherPlayer, params.substring(0, last));
			}
		}

		// parsing without a player
		if (player == null) {
			return null; // might happen, for instance, when parsing placeholders temporarily, in GUIs ; it's important to return null so that it
							// will be replaced later
		}

		// this player
		return parse(player, params);
	}

	private static String parse(Player player, String params) {
		// server variable
		if (params.startsWith("svariable_formatted_")) {
			String variable = params.substring("svariable_formatted_".length());
			String value = BoardLocalQC.inst().getServerVariable(variable);
			Double valueNb = NumberUtils.doubleOrNull(value);
			return valueNb != null ? StringUtils.formatNumber(valueNb) : value;
		}
		if (params.startsWith("svariable_")) {
			String variable = params.substring("svariable_".length());
			String value = BoardLocalQC.inst().getServerVariable(variable);
			return value;
		}
		// global variable
		if (params.startsWith("gvariable_formatted_")) {
			final String variable = params.substring("gvariable_formatted_".length());
			final String value = ConfigQC.globalVariables.getOrDefault(variable, ConfigQC.unknownGlobalVariableResult);
			final Double valueNb = NumberUtils.doubleOrNull(value);
			return valueNb != null ? StringUtils.formatNumber(valueNb) : value;
		}
		if (params.startsWith("gvariable_")) {
			final String variable = params.substring("gvariable_".length());
			final String value = ConfigQC.globalVariables.getOrDefault(variable, ConfigQC.unknownGlobalVariableResult);
			return value;
		}
		// not loaded
		UserQC user = UserQC.cachedOrNull(player);
		if (user == null) {
			return ConfigGCore.unknownPlaceholderResult;
		}
		params = params.toLowerCase();
		Replacer replacer = Replacer.justPlayer(player);
		// active quest
		if (params.startsWith("activequest_")) {
			params = params.substring("activequest_".length());
			int questIndexEnd = params.indexOf('_', 1);
			Integer questIndex = questIndexEnd == -1 ? (Integer) null : NumberUtils.integerOrNull(params.substring(0, questIndexEnd));
			if (questIndex != null) {
				params = params.substring(questIndexEnd + 1);
			} else {
				questIndex = 0;
			}
			List<Quest> quests = user.getDisplaySortedCachedActiveQuests(); // user.getDisplaySortedCachedActiveQuestsNonSecret();
			Quest quest = quests != null && questIndex < quests.size() ? quests.get(questIndex) : null;
			if (quest != null) {
				return parseQuest(player, user, quest.getModel(), params, replacer);
			}
			return ConfigGCore.unknownPlaceholderResult;
		}
		// specific quest
		if (params.startsWith("quest_")) {
			params = params.substring("quest_".length());
			int index = -1;
			while ((index = params.indexOf('_', index + 1)) != -1) {
				ElementModel model = ConfigQC.models.getElement(params.substring(0, index)).orNull();
				if (model != null) {
					return parseQuest(player, user, model, params.substring(index + 1), replacer);
				}
			}
			return ConfigGCore.unknownPlaceholderResult;
		}
		// pool
		if (params.startsWith("pool_")) {
			params = params.substring("pool_".length());
			int index = -1;
			while ((index = params.indexOf('_', index + 1)) != -1) {
				ElementPool pool = ConfigQC.pools.getElement(params.substring(0, index)).orNull();
				if (pool != null) {
					return parsePool(player, user, pool, params.substring(index + 1), replacer);
				}
			}
			return ConfigGCore.unknownPlaceholderResult;
		}
		// variable
		if (params.startsWith("variable_formatted_")) {
			String variable = params.substring("variable_formatted_".length());
			String value = user.getVariable(variable);
			Double valueNb = NumberUtils.doubleOrNull(value);
			return valueNb != null ? StringUtils.formatNumber(valueNb) : value;
		}
		if (params.startsWith("variable_")) {
			String variable = params.substring("variable_".length());
			String value = user.getVariable(variable);
			return value;
		}
		// toggles
		if (params.equals("journal_toggle")) {
			return "" + user.isJournalToggle();
		}
		if (params.equals("gps_toggle")) {
			return "" + user.isGPSToggle();
		}
		if (params.equals("actionbar_toggle")) {
			return "" + user.isActionbarToggle();
		}
		if (params.equals("bossbar_toggle")) {
			return "" + user.isBossbarToggle();
		}
		if (params.equals("scoreboard_toggle")) {
			return "" + user.isScoreboardToggle();
		}
		if (params.equals("title_toggle")) {
			return "" + user.isTitleToggle();
		}
		// points
		if (params.startsWith("points_")) {
			PointsCategory category = ConfigQC.pointsCategories.get(params.substring("points_".length()));
			Statistic statistic = category == null ? null : StatisticsQC.points(category);
			Double points = statistic == null ? null : BoardStatistics.inst().getCachedValue(statistic, player.getUniqueId());
			return points == null ? "0" : "" + points;
		}
		if (params.startsWith("points_formatted_")) {
			PointsCategory category = ConfigQC.pointsCategories.get(params.substring("points_formatted_".length()));
			Statistic statistic = category == null ? null : StatisticsQC.points(category);
			Double points = statistic == null ? null : BoardStatistics.inst().getCachedValue(statistic, player.getUniqueId());
			return points == null ? "0" : StringUtils.formatNumber(points);
		}
		// allcompletions
		if (params.startsWith("allcompletions")) {
			params = params.substring("allcompletions".length());
			// find end types
			Set<QuestEndType> endTypes = new HashSet<>();
			int index = 0;
			while ((index = params.lastIndexOf('_')) != -1) {
				QuestEndType type = ObjectUtils.safeValueOf(params.substring(index + 1), QuestEndType.class);
				if (type == null) {
					break;
				}
				endTypes.add(type);
				params = params.substring(0, index);
			}
			// there's a remaining separator
			if (!params.isEmpty() && params.charAt(0) == '_') {
				params = params.substring(1);
			}
			// all
			if (params.isEmpty()) {
				return "" + user.getQuestHistory().countElements(null, endTypes);
			}
			// group
			if (params.startsWith("group_")) {
				ElementGroup group = ConfigQC.groups.getElement(params.substring("group_".length())).orNull();
				if (group != null) {
					return "" + group.getQuests().parse(replacer).orEmptyList().stream()
							.mapToInt(model -> user.getQuestHistory().countElements(model.getId(), endTypes)).sum();
				}
			}
			// invalid placeholder
			return ConfigGCore.unknownPlaceholderResult;
		}
		// togglesetting
		if (params.startsWith("togglesetting_")) {
			ToggleSetting setting = ObjectUtils.safeValueOf(params.substring("togglesetting_".length()), ToggleSetting.class);
			return setting != null ? "" + setting.isToggled(user) : ConfigGCore.unknownPlaceholderResult;
		}
		// invalid placeholder
		return null;
	}

	private static String parseQuest(Player player, UserQC user, ElementModel model, String params, Replacer replacer) {
		// id
		if (params.equals("id")) { // for 'active quest' most likely
			return model.getId();
		}
		// concurrentcount
		if (params.equals("concurrentcount")) {
			return "" + BoardQuests.inst().streamResultValues(s -> s.filter(quest -> quest.getModelId().equalsIgnoreCase(model.getId())).count());
		}

		// ---------- history
		// completions
		if (params.startsWith("completions")) {
			int index = params.indexOf('_');
			QuestEndType endType = index == -1 ? QuestEndType.SUCCESS : ObjectUtils.safeValueOf(params.substring(index + 1), QuestEndType.class);
			if (endType != null) {
				return String.valueOf(user.getQuestHistory().countElements(model.getId(), CollectionUtils.asList(endType)));
			}
			return ConfigGCore.unknownPlaceholderResult;
		}
		// cooldown
		if (params.equals("cooldown")) {
			Long end = user.getCooldownEnd(model, player, replacer);
			return end == null ? ConfigGCore.unknownPlaceholderResult : StringUtils.formatDurationMillis(end - System.currentTimeMillis());
		}
		if (params.equals("cooldownmillis")) {
			Long end = user.getCooldownEnd(model, player, replacer);
			return end == null ? "0" : "" + (end - System.currentTimeMillis());
		}
		// lastcompletion
		if (params.startsWith("lastcompletion")) {
			int index = params.indexOf('_');
			QuestEndType endType = index == -1 ? QuestEndType.SUCCESS : ObjectUtils.safeValueOf(params.substring(index + 1), QuestEndType.class);
			if (endType != null) {
				QuestHistoryElement last = user.getQuestHistory().getLatestElement(model.getId(), CollectionUtils.asList(endType));
				if (last != null) {
					return StringUtils.formatDurationMillis(System.currentTimeMillis() - last.getEnded());
				}
			}
			return ConfigGCore.unknownPlaceholderResult;
		}
		if (params.equals("lastcompletionmillis")) {
			int index = params.indexOf('_');
			QuestEndType endType = index == -1 ? QuestEndType.SUCCESS : ObjectUtils.safeValueOf(params.substring(index + 1), QuestEndType.class);
			if (endType != null) {
				QuestHistoryElement last = user.getQuestHistory().getLatestElement(model.getId(), CollectionUtils.asList(endType));
				if (last != null) {
					return String.valueOf(System.currentTimeMillis() - last.getEnded());
				}
			}
			return "0";
		}

		// ---------- model properties
		// name
		if (params.equals("name")) {
			return model.getDisplayName().parse(replacer).orElse(ConfigGCore.unknownPlaceholderResult);
		}
		// description
		if (params.startsWith("description")) {
			int index = params.indexOf('_');
			Integer lineIndex = index == -1 ? (Integer) 0 : NumberUtils.integerOrNull(params.substring(index + 1));
			if (lineIndex != null) {
				Text description = model.getDescriptionPlaceholder().parse(replacer).orNull();
				List<String> lines = description == null ? null : description.parseLines();
				if (lines != null && lineIndex < lines.size()) {
					return lines.get(lineIndex);
				}
			}
			return ConfigGCore.unknownPlaceholderResult;
		}
		// state
		if (params.equals("state")) {
			QuestStatus status = user.getQuestStatus(model, player, replacer);
			return status.equals(QuestStatus.PROGRESS) ? user.getCachedActiveQuest(model.getId()).getState().toString() : status.toString();
		}

		// ---------- requires running quest
		Quest quest = user.getCachedActiveQuest(model.getId());
		if (quest == null) {
			return ConfigGCore.unknownPlaceholderResult;
		}
		if (params.startsWith("objective")) {
			return StringUtils.replacementToString(QuestUtilsText.parseObjectivePlaceholders(DetailedProgressionMode.PLACEHOLDER, params, quest, false), true);
		}
		if (params.equals("remainingtime")) {
			Long timeLimitMillis = !model.getTimeLimit().readContains() ? null : model.getTimeLimit().getDuration().parse(quest).orNull();
			if (timeLimitMillis != null) {
				return StringUtils.formatDurationMillis(timeLimitMillis - quest.getUptime());
			}
			return ConfigGCore.unknownPlaceholderResult;
		}
		if (params.equals("remainingtimebranch")) {
			Branch branch = quest.branchesStreamResult(stream -> stream.filter(br -> br.getTimeLimitTicks() > 0)
					.sorted(Comparator.comparing((Branch br) -> br.getTimeLimitTicks())).findFirst().orElse(null));
			if (branch != null) {
				return StringUtils.formatDurationTicks(branch.getTimeLimitTicks());
			}
			return ConfigGCore.unknownPlaceholderResult;
		}
		if (params.startsWith("uptimemillis")) {
			return "" + quest.getUptime();
		}
		if (params.startsWith("uptime")) {
			return StringUtils.formatDurationMillis(quest.getUptime());
		}
		// invalid placeholder
		return null;
	}

	private static String parsePool(Player player, UserQC user, ElementPool pool, String params, Replacer replacer) {
		// cooldown
		if (params.equals("cooldown")) {
			Long end = user.getPoolCooldownEnd(pool, replacer);
			return end == null ? ConfigGCore.unknownPlaceholderResult : StringUtils.formatDurationMillis(end - System.currentTimeMillis());
		}
		if (params.equals("cooldownmillis")) {
			Long end = user.getPoolCooldownEnd(pool, replacer);
			return end == null ? "0" : "" + (end - System.currentTimeMillis());
		}
		// streak
		if (params.equals("streak")) {
			return "" + user.getQuestPools().getStreak(pool);
		}
		// invalid placeholder
		return null;
	}

}
