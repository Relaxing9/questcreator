package com.guillaumevdn.questcreator.commands;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.versioncompat.Compat;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.util.UserOperator;

public class ArgActionbar extends CommandArgument {

	// base
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_ACTIONBAR_OTHERS, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	public ArgActionbar() {
		super(QuestCreator.inst(), Utils.asList("actionbar", "abar"), "toggle your quest actionbar", QCPerm.QUESTCREATOR_COMMAND_ACTIONBAR, false, paramPlayer, paramSilent);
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
					user.setActionbarToggle(!user.isActionbarToggle());
					if (!self && !silent) (user.isActionbarToggle() ? QCLocale.MSG_QUESTCREATOR_ACTIONBARTOGGLEONSENDER : QCLocale.MSG_QUESTCREATOR_ACTIONBARTOGGLEOFFSENDER).send(sender, "{player}", target.getName());
					// send message
					Player onlineTarget = target.getPlayer();
					if (onlineTarget != null) {
						(user.isActionbarToggle() ? QCLocale.MSG_QUESTCREATOR_ACTIONBARTOGGLEON : QCLocale.MSG_QUESTCREATOR_ACTIONBARTOGGLEOFF).send(target);
						if (!user.isActionbarToggle()) {
							Compat.INSTANCE.sendActionBar(onlineTarget, "");
						}
					}
				}
			}.operate();
		}
	}

}
