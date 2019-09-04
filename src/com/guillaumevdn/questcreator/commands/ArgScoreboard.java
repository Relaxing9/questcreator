package com.guillaumevdn.questcreator.commands;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.util.UserOperator;

public class ArgScoreboard extends CommandArgument {

	// base
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_SCOREBOARD_OTHERS, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	public ArgScoreboard() {
		super(QuestCreator.inst(), Utils.asList("scoreboard", "scb"), "toggle your quest scoreboard", QCPerm.QUESTCREATOR_COMMAND_SCOREBOARD, false, paramPlayer, paramSilent);
	}

	// perform
	@Override
	public void perform(CommandCall call) {
		final CommandSender sender = call.getSender();
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			final boolean silent = paramSilent.has(call);
			final boolean self = sender.getName().equalsIgnoreCase(target.getName());
			// get pools
			final UserInfo info = new UserInfo(target);
			new UserOperator(info) {
				@Override
				protected void process(QCUser user) {
					// reset
					user.setScoreboardToggle(!user.isScoreboardToggle());
					if (!self && !silent) (user.isScoreboardToggle() ? QCLocale.MSG_QUESTCREATOR_SCOREBOARDTOGGLEONSENDER : QCLocale.MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFFSENDER).send(sender, "{player}", target.getName());
					// update scoreboard
					Player onlineTarget = target.getPlayer();
					if (onlineTarget != null) {
						(user.isScoreboardToggle() ? QCLocale.MSG_QUESTCREATOR_SCOREBOARDTOGGLEON : QCLocale.MSG_QUESTCREATOR_SCOREBOARDTOGGLEOFF).send(target);
						if (user.isScoreboardToggle()) {
							QuestCreator.inst().getQuestManager().updateScoreboard(onlineTarget);
						} else {
							QuestCreator.inst().getQuestManager().removeScoreboard(onlineTarget);
						}
					}
				}
			}.operate();
		}
	}

}
