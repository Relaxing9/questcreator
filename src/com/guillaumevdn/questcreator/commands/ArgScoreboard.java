package com.guillaumevdn.questcreator.commands;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;

// TODO : add -player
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
