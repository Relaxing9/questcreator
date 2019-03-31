package be.pyrrh4.questcreator.commands;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.command.Param;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.model.Model;

public class ArgStats extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_STATS_OTHERS, false, false);

	public ArgStats() {
		super(QuestCreator.inst(), Utils.asList("stats", "statistics"), "show the quests statistics", QCPerm.QUESTCREATOR_COMMAND_STATS, false, paramPlayer);
	}

	@Override
	public void perform(CommandCall call) {
		CommandSender sender = call.getSender();
		Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			// show stats
			QCUser data =QCUser.get(target);
			List<String> activeNames = Utils.emptyList(), completedNames = Utils.emptyList();
			for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(target))) {
				activeNames.add(quest.getModel().getName(target));
			}
			for (String completedId : data.getQuestHistoryModelsIds()) {
				Model model = QuestCreator.inst().getModuleManager().getModel(completedId);
				Integer max = model != null ? model.getMaxCompletions(target) : null;
				if (max != null) {
					completedNames.add(model == null ? completedId : model.getName(target) + " (" + data.getQuestHistorySize(completedId) + (max < 1 ? ")" : "/" + max + ")"));
				}
			}
			QCLocale.MSG_QUESTCREATOR_STATS.send(sender, "{player}", target.getName(), "{active_quests}", Utils.asNiceString(activeNames, true), "{completed_quests}", Utils.asNiceString(completedNames, true));
		}
	}

}
