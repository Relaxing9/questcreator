package com.guillaumevdn.questcreator.integration.placeholderapi;

import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.quest.BranchProgression;
import com.guillaumevdn.questcreator.quest.ObjectProgression;
import com.guillaumevdn.questcreator.util.QuestHistoryElement;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.Utils;
import me.clip.placeholderapi.PlaceholderHook;

public class QuestPlaceholdersHook extends PlaceholderHook {

	@Override
	public String onPlaceholderRequest(Player player, String params) {
		if (player == null) {
			return "{require player parameter}";
		}
		// %questcreator_status_<model id>%
		if (params.toLowerCase().startsWith("status_")) {
			String modelId = params.substring("status_".length());
			Quest quest = QuestCreator.inst().getData().getQuests().getElement(new UserInfo(player), modelId);
			if (quest != null) {
				return quest.getState().toString().toLowerCase();
			}
			QCUser user = QCUser.get(player);
			if (!user.isCooldownOver(modelId)) {
				return "cooldown";
			}
			return "notrunning";
		}
		// %questcreator_completions_all%
		if (params.toLowerCase().equals("completions_all")) {
			return String.valueOf(QCUser.get(player).getQuestHistory().size());
		}
		// %questcreator_completions_group_<group id>%
		if (params.toLowerCase().startsWith("completions_group_")) {
			String groupId = params.substring("completions_group_".length());
			Group group = QuestCreator.inst().getModuleManager().getGroup(groupId);
			return String.valueOf(group != null ? QCUser.get(player).getQuestHistorySize(group) : 0);
		}
		// %questcreator_completions_<model id>%
		if (params.toLowerCase().startsWith("completions_")) {
			String modelId = params.substring("completions_".length());
			return String.valueOf(QCUser.get(player).getQuestHistorySize(modelId));
		}
		// %questcreator_cooldownmillis_<model id>%
		if (params.toLowerCase().startsWith("cooldownmillis_")) {
			String modelId = params.substring("cooldownmillis_".length());
			return String.valueOf(QCUser.get(player).getRemainingCooldown(modelId));
		}
		// %questcreator_cooldown_<model id>%
		if (params.toLowerCase().startsWith("cooldown_")) {
			String modelId = params.substring("cooldown_".length());
			long cooldown = QCUser.get(player).getRemainingCooldown(modelId);
			return cooldown == 0L ? "none" : Utils.formatDurationMillis(cooldown);
		}
		// %questcreator_lastcompletionmillis_<model id>%
		if (params.toLowerCase().startsWith("lastcompletionmillis_")) {
			String modelId = params.substring("lastcompletionmillis_".length());
			QuestHistoryElement last = QCUser.get(player).getLastQuestHistory(modelId);
			return last == null ? "none" : String.valueOf(last.getEnded());
		}
		// %questcreator_lastcompletion_<model id>%
		if (params.toLowerCase().startsWith("lastcompletion_")) {
			String modelId = params.substring("lastcompletion_".length());
			QuestHistoryElement last = QCUser.get(player).getLastQuestHistory(modelId);
			return last == null ? "none" : Utils.formatDurationMillis(System.currentTimeMillis() - last.getEnded());
		}
		// %questcreator_variable_<variable name>%
		if (params.toLowerCase().startsWith("variable_")) {
			String variable = params.substring("variable_".length());
			return QCUser.get(player).getVariable(variable);
		}
		// %questcreator_hasjournaltoggle%
		if (params.equals("hasjournaltoggle")) {
			return QCUser.get(player).isJournalToggle() ? "yes" : "no";
		}
		// %questcreator_activequest_name%
		if (params.equals("activequest_name")) {
			Quest quest = QuestCreator.inst().getQuestManager().getLastProgressedQuest(player);
			if (quest != null) {
				String name = quest.getModel().getName(player);
				if (name != null) return name;
			}
			return "/";
		}
		// %questcreator_activequest_objectivename%
		if (params.equals("activequest_objectivename")) {
			Quest quest = QuestCreator.inst().getQuestManager().getLastProgressedQuest(player);
			if (quest != null) {
				Pair<BranchProgression, QObject> active = quest.getActivePlayerObject();
				if (active != null && System.currentTimeMillis() >= active.getA().getActiveObject().getWaitingTimeEnd()) {
					String name = active.getB().getName(player);
					if (name != null) return name;
				}
			}
			return "/";
		}
		// %questcreator_activequest_objectiveprogressname%
		if (params.equals("activequest_objectiveprogressname")) {
			Quest quest = QuestCreator.inst().getQuestManager().getLastProgressedQuest(player);
			if (quest != null) {
				Pair<BranchProgression, QObject> active = quest.getActivePlayerObject();
				if (active != null && System.currentTimeMillis() >= active.getA().getActiveObject().getWaitingTimeEnd()) {
					String name = active.getB().getProgressName(player);
					if (name != null) return name;
				}
			}
			return "/";
		}
		// %questcreator_activequest_objectiveprogression%
		if (params.equals("activequest_objectiveprogression")) {
			Quest quest = QuestCreator.inst().getQuestManager().getLastProgressedQuest(player);
			if (quest != null) {
				Pair<BranchProgression, QObject> active = quest.getActivePlayerObject();
				if (active != null && System.currentTimeMillis() >= active.getA().getActiveObject().getWaitingTimeEnd()) {
					ObjectProgression progress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (progress != null) return Utils.round(progress.getCurrent());
				}
			}
			return "/";
		}
		// %questcreator_activequest_objectiveprogressionpercentage%
		if (params.equals("activequest_objectiveprogressionpercentage")) {
			Quest quest = QuestCreator.inst().getQuestManager().getLastProgressedQuest(player);
			if (quest != null) {
				Pair<BranchProgression, QObject> active = quest.getActivePlayerObject();
				if (active != null && System.currentTimeMillis() >= active.getA().getActiveObject().getWaitingTimeEnd()) {
					ObjectProgression progress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (progress != null) {
						return Utils.round(progress.calculatePercentage());
					}
				}
			}
			return "/";
		}
		// %questcreator_activequest_objectivegoal%
		if (params.equals("activequest_objectivegoal")) {
			Quest quest = QuestCreator.inst().getQuestManager().getLastProgressedQuest(player);
			if (quest != null) {
				Pair<BranchProgression, QObject> active = quest.getActivePlayerObject();
				if (active != null && System.currentTimeMillis() >= active.getA().getActiveObject().getWaitingTimeEnd()) {
					ObjectProgression progress = active.getA().getActiveObject().getObjectProgression().get(active.getB().getId());
					if (progress != null) return Utils.round(progress.getGoal());
				}
			}
			return "/";
		}
		return "{unknown placeholder}";
	}

}
