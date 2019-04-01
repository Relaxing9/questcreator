package be.pyrrh4.questcreator.commands;

import java.util.List;

import org.bukkit.OfflinePlayer;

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
import be.pyrrh4.questcreator.util.QuestOperator;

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
