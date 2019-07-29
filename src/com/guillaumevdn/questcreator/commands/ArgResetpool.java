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
import com.guillaumevdn.questcreator.module.pool.Pool;
import com.guillaumevdn.questcreator.util.UserOperator;

public class ArgResetpool extends CommandArgument {

	private static final Param paramAll = new Param(Utils.asList("all"), null, QCPerm.QUESTCREATOR_COMMAND_RESETPOOL_ALL, false, false);
	private static final Param paramPool = new Param(Utils.asList("pool", "p"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_RESETPOOL_OTHERS, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	static {
		paramAll.setIncompatibleWith(paramPool);
		paramPool.setIncompatibleWith(paramAll);
	}

	public ArgResetpool() {
		super(QuestCreator.inst(), Utils.asList("resetpool"), "reset the quest pool history", QCPerm.QUESTCREATOR_COMMAND_RESETPOOL, false, paramAll, paramPool, paramPlayer, paramSilent);
	}

	@Override
	protected void perform(final CommandCall call) {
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
					// reset all
					if (paramAll.has(call)) {
						if (!paramAll.ensureAuthorization(call)) {
							return;
						}
						// no pools
						if (user.getPoolData().isEmpty()) {
							QCLocale.MSG_QUESTCREATOR_NOPOOLHISTORY.send(sender, "{player}", target.getName());
							return;
						}
						// clear all
						user.clearPoolData();
						QCLocale.MSG_QUESTCREATOR_RESETPOOLALL.send(sender, "{player}", target.getName());
						if (!self && !silent) QCLocale.MSG_QUESTCREATOR_RESETPOOLALLBY.send(target, "{player}", sender.getName());
						// auto start pools
						Player onlineTarget = target.getPlayer();
						if (onlineTarget != null) QuestCreator.inst().getQuestManager().autoStartPools(onlineTarget);
					}
					// reset
					else {
						// specified pool
						Pool pool = paramPool.get(call, QuestCreator.POOL_PARSER);
						if (pool != null) {
							// reset
							QCUser.get(target).removePoolData(pool.getId(), true);
							QCLocale.MSG_QUESTCREATOR_RESETPOOL.send(sender, "{player}", target.getName(), "{pool}", pool.getId());
							if (!self && !silent) QCLocale.MSG_QUESTCREATOR_RESETPOOLBY.send(target, "{player}", sender.getName(), "{pool}", pool.getId());
							// auto start pools
							Player onlineTarget = target.getPlayer();
							if (onlineTarget != null) QuestCreator.inst().getQuestManager().autoStartPools(onlineTarget);
						}
					}
				}
			}.operate();
		}
	}

}
