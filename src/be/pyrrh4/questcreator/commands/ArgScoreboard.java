package be.pyrrh4.questcreator.commands;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;

public class ArgScoreboard extends CommandArgument {

	public ArgScoreboard() {
		super(QuestCreator.inst(), Utils.asList("scoreboard", "scb"), "toggle your quest scoreboard", QCPerm.QUESTCREATOR_COMMAND_SCOREBOARD, true);
	}

	@Override
	public void perform(CommandCall call) {
		Player player = call.getSenderAsPlayer();
		// toggle
		QCUser user = QCUser.get(player);
		user.setScoreboardToggle(!user.isScoreboardToggle());
		if (user.isScoreboardToggle()) {
			QuestCreator.inst().getQuestManager().updateScoreboard(player);
		} else {
			QuestCreator.inst().getQuestManager().removeScoreboard(player);
		}
		(user.isScoreboardToggle() ? QCLocale.MSG_QUESTCREATOR_SCOREBOARDTOGGLEON : QCLocale.MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFF).send(player);
	}

}
