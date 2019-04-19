package com.guillaumevdn.questcreator.commands;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.pool.Pool;
import com.guillaumevdn.questcreator.util.UserOperator;

public class ArgResetPool extends CommandArgument {

	private static final Param paramAll = new Param(Utils.asList("all"), null, QCPerm.QUESTCREATOR_COMMAND_RESETPOOL_ALL, false, false);
	private static final Param paramPool = new Param(Utils.asList("pool", "p"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_RESETPOOL_OTHERS, false, false);

	static {
		paramAll.setIncompatibleWith(paramPool);
		paramPool.setIncompatibleWith(paramAll);
	}

	public ArgResetPool() {
		super(QuestCreator.inst(), Utils.asList("resetpool"), "reset the quest pool history", QCPerm.QUESTCREATOR_COMMAND_RESETPOOL, false, paramAll, paramPool, paramPlayer);
	}

	@Override
	protected void perform(final CommandCall call) {
		final CommandSender sender = call.getSender();
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			// get pools
			final UserInfo info = new UserInfo(target);
			new UserOperator(info) {
				@Override
				protected void process(QCUser user) {
					// reset all
					if (paramAll.has(call)) {
						if (!paramAll.ensureAuthorization(call)) {
							return;
						}
						// no pools
						if (user.getPoolHistories().isEmpty()) {
							
						}
						if (user.getQuestHistory().isEmpty()) {
							QCLocale.MSG_QUESTCREATOR_NOPOOLHISTORY.send(sender, "{player}", target.getName());
							return;
						}
						// clear all
						user.clearPoolHistory();
						QCLocale.MSG_QUESTCREATOR_RESETPOOLALL.send(sender, "{player}", target.getName());
						QCLocale.MSG_QUESTCREATOR_RESETPOOLALLBY.send(target, "{player}", sender.getName());
					}
					// reset
					else {
						final boolean self = sender.getName().equalsIgnoreCase(target.getName());
						// specified pool
						Pool pool = paramPool.get(call, QuestCreator.POOL_PARSER);
						if (pool != null) {
							// reset
							QCUser.get(target).removePoolHistory(pool.getId(), true);
							QCLocale.MSG_QUESTCREATOR_RESETPOOL.send(sender, "{player}", target.getName(), "{pool}", pool.getId());
							if (!self) QCLocale.MSG_QUESTCREATOR_RESETPOOLBY.send(target, "{player}", sender.getName(), "{pool}", pool.getId());
						}
					}
				}
			}.operate();
		}
	}

}
