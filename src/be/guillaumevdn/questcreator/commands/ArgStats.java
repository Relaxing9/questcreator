package be.guillaumevdn.questcreator.commands;

import java.util.List;

import org.bukkit.OfflinePlayer;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QCPerm;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.QCUser;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.model.Model;
import be.guillaumevdn.questcreator.util.QuestOperator;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.command.CommandArgument;
import be.guillaumevdn.gcore.lib.command.CommandCall;
import be.guillaumevdn.gcore.lib.command.Param;
import be.guillaumevdn.gcore.lib.util.Utils;

public class ArgStats extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_STATS_OTHERS, false, false);

	public ArgStats() {
		super(QuestCreator.inst(), Utils.asList("stats", "statistics"), "show the quests statistics", QCPerm.QUESTCREATOR_COMMAND_STATS, false, paramPlayer);
	}

	@Override
	public void perform(final CommandCall call) {
		// get target
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			// get quests
			final UserInfo info = new UserInfo(target);
			new QuestOperator(info) {
				@Override
				protected void process(QCUser user, List<Quest> quests) {
					// get active quests
					List<String> activeNames = Utils.emptyList();
					for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(target))) {
						activeNames.add(quest.getModel().getName(target.getPlayer()));
					}
					// get completed quests
					List<String> completedNames = Utils.emptyList();
					for (String completedId : user.getQuestHistoryModelsIds()) {
						Model model = QuestCreator.inst().getModuleManager().getModel(completedId);
						Integer max = model != null ? model.getMaxCompletions(target.getPlayer()) : null;
						if (max != null) {
							completedNames.add(model == null ? completedId : model.getName(target.getPlayer()) + " (" + user.getQuestHistorySize(completedId) + (max < 1 ? ")" : "/" + max + ")"));
						}
					}
					// show stats
					QCLocale.MSG_QUESTCREATOR_STATS.send(call.getSender(), "{player}", target.getName(), "{active_quests}", Utils.asNiceString(activeNames, true), "{completed_quests}", Utils.asNiceString(completedNames, true));
				}
			}.operate();
		}
	}

}
