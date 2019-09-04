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

public class ArgBossbar extends CommandArgument {

	// base
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_BOSSBAR_OTHERS, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	public ArgBossbar() {
		super(QuestCreator.inst(), Utils.asList("bossbar", "bbar"), "toggle your quest bossbar", QCPerm.QUESTCREATOR_COMMAND_BOSSBAR, false, paramPlayer, paramSilent);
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
					user.setBossbarToggle(!user.isBossbarToggle());
					if (!self && !silent) (user.isBossbarToggle() ? QCLocale.MSG_QUESTCREATOR_BOSSBARTOGGLEONSENDER : QCLocale.MSG_QUESTCREATOR_BOSSBARTOGGLEOFFSENDER).send(sender, "{player}", target.getName());
					// send message
					Player onlineTarget = target.getPlayer();
					if (onlineTarget != null) {
						(user.isBossbarToggle() ? QCLocale.MSG_QUESTCREATOR_BOSSBARTOGGLEON : QCLocale.MSG_QUESTCREATOR_BOSSBARTOGGLEOFF).send(target);
					}
				}
			}.operate();
		}
	}

}
