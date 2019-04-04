package be.guillaumevdn.questcreator.commands;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QCPerm;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.QCUser;
import be.guillaumevdn.gcore.lib.command.CommandArgument;
import be.guillaumevdn.gcore.lib.command.CommandCall;
import be.guillaumevdn.gcore.lib.util.Utils;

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
