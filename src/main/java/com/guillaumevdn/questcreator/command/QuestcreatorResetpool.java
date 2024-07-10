package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.command.ArgumentPool;
import com.guillaumevdn.questcreator.lib.gui.PoolSelectGUI;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.pool.PoolUtils;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorResetpool extends AbstractUserManipulationCommand {

	private ArgumentPool argumentPool = addArgument(new ArgumentPool(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsagePool));
	private Parameter parameterAll = addParameter(false, PermissionQC.inst().questcreatorCommandResetpoolAll, "all");
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorResetpool() {
		super(PermissionQC.inst().questcreatorCommandResetpool, PermissionQC.inst().questcreatorCommandResetpoolOthers,
				TextQC.commandDescriptionQuestcreatorResetpool, ConfigQC.commandsAliasesResetpool, false);
		setIncompatible(argumentPool, parameterAll);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementPool pool = argumentPool.get(call);
		boolean all = parameterAll.has(call);
		boolean silent = parameterSilent.has(call);
		Player online = PlayerUtils.getOnline(target);

		// all
		if (all) {
			if (user.getQuestPools().getPools().isEmpty() && online == null) {
				TextQC.messageCommandQuestcreatorResetpoolEmpty.send(call);
			} else {
				user.getQuestPools().getPools()
						.forEach(p -> TextQC.messageCommandQuestcreatorResetpool.replace("{pool}", () -> p.getId()).send(target, call.getSender(), silent));
				user.getQuestPools().clear(user);

				if (online != null) {
					PoolUtils.attemptProcessAll(online);
					TextQC.messageCommandQuestcreatorResetpoolReprocessed
							.replace("{pools}", () -> StringUtils.toTextString(", ", ConfigQC.pools.values().stream().map(ElementPool::getId)))
							.send(target, call.getSender(), silent);
				}
			}
		}
		// not all
		else {
			// no pool
			if (pool == null) {
				if (call.getSenderPlayer() != null && target.isOnline() /* otherwise it won't work, data will be unloaded */) {
					PoolSelectGUI.open(ConfigQC.pools.values(), call.getSenderPlayer(), Replacer.justPlayer(call.getSenderPlayer()),
							p -> attemptReset(user, p, target, call, silent), () -> TextQC.messageCommandQuestcreatorResetpoolEmpty.send(call));
				} else {
					TextQC.messageCommandQuestcreatorResetpoolEmpty.send(call);
				}
			}
			// specified pool
			else {
				attemptReset(user, pool, target, call, silent);
			}
		}

	}

	private void attemptReset(UserQC user, ElementPool pool, OfflinePlayer target, CommandCall call, boolean silent) {
		Player online = PlayerUtils.getOnline(target);
		if (user.getQuestPools().removeElement(user, pool) || online == null) {
			PoolUtils.attemptProcess(pool, online, Replacer.justPlayer(online));
			TextQC.messageCommandQuestcreatorResetpool.replace("{pool}", () -> pool.getDisplayName().parse(Replacer.of(target.getPlayer())).orNull())
					.send(target, call.getSender(), silent);
		} else {
			TextQC.messageCommandQuestcreatorResetpoolEmpty.send(call);
		}
	}

}
