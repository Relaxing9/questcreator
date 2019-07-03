package com.guillaumevdn.questcreator.commands;

import java.util.List;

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
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.util.QCUtils;
import com.guillaumevdn.questcreator.util.QuestOperator;

public class ArgStop extends CommandArgument {

	private static final Param paramAll = new Param(Utils.asList("all"), null, QCPerm.QUESTCREATOR_COMMAND_STOP_ALL, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_STOP_OTHERS, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	static {
		paramAll.setIncompatibleWith(paramQuest);
		paramQuest.setIncompatibleWith(paramAll);
	}

	public ArgStop() {
		super(QuestCreator.inst(), Utils.asList("stop", "cancel"), "cancel a quest", QCPerm.QUESTCREATOR_COMMAND_STOP, false, paramAll, paramQuest, paramPlayer, paramSilent);
	}

	@Override
	protected void perform(final CommandCall call) {
		// get target
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			final CommandSender sender = call.getSender();
			final boolean self = sender.getName().equalsIgnoreCase(target.getName());
			final boolean admin = paramPlayer.has(call);
			final boolean silent = paramSilent.has(call);
			// get quests
			final UserInfo info = new UserInfo(target);
			new QuestOperator(info) {
				@Override
				protected void process(QCUser user, List<Quest> quests) {
					// stop all
					if (paramAll.has(call)) {
						if (!paramAll.ensureAuthorization(call)) {
							return;
						}
						// no quests
						if (quests.isEmpty()) {
							QCLocale.MSG_QUESTCREATOR_NOACTIVEQUEST.send(sender, "{player}", target.getName());
							return;
						}
						// stop all
						else {
							for (Quest quest : quests) {
								// can't stop
								if (!admin && !quest.getModel().getAllowStop(target.getPlayer()) && !QCPerm.QUESTCREATOR_ADMIN.has(sender)) {
									QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(sender, "{quest}", quest.getModel().getName(target.getPlayer()));
									continue;
								}
								// stop
								quest.stop(admin ? StopCause.COMMAND : StopCause.COMMAND_ADMIN, false, false, true);
								QCLocale.MSG_QUESTCREATOR_STOPQUEST.send(sender, "{player}", target.getName(), "{quest}", quest.getModel().getName(target.getPlayer()));
								if (!self && !silent) QCLocale.MSG_QUESTCREATOR_STOPQUESTBY.send(target, "{player}", sender.getName(), "{quest}", quest.getModel().getName(target.getPlayer()));
							}
						}
					}
					// stop
					else {
						final Player target = paramPlayer.getPlayer(call, true);
						if (target != null) {
							final boolean self = sender.getName().equalsIgnoreCase(target.getName());
							final boolean admin = paramPlayer.has(call);
							// specified model
							Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
							if (model != null) {
								// not active quest
								Quest quest = QCUtils.getActiveQuest(quests, model.getId());
								if (quest == null) {
									QCLocale.MSG_QUESTCREATOR_NOTACTIVEQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target));
									return;
								}
								// can't stop
								if (!admin && !quest.getModel().getAllowStop(target) && !QCPerm.QUESTCREATOR_ADMIN.has(sender)) {
									QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(sender, "{quest}", quest.getModel().getName(target));
									return;
								}
								// cancel
								quest.stop(admin ? StopCause.COMMAND : StopCause.COMMAND_ADMIN, false, false, true);
								QCLocale.MSG_QUESTCREATOR_STOPQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target));
								if (!self && !silent) QCLocale.MSG_QUESTCREATOR_STOPQUESTBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target));
							}
						}
					}
				}
			}.operate();
		}
	}

}
