package com.guillaumevdn.questcreator.commands;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.util.UserOperator;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgReset extends CommandArgument {

	private static final Param paramAll = new Param(Utils.asList("all"), null, QCPerm.QUESTCREATOR_COMMAND_RESET_ALL, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_RESET_OTHERS, false, false);

	static {
		paramAll.setIncompatibleWith(paramQuest);
		paramQuest.setIncompatibleWith(paramAll);
	}

	public ArgReset() {
		super(QuestCreator.inst(), Utils.asList("reset"), "reset the quest history", QCPerm.QUESTCREATOR_COMMAND_RESET, false, paramAll, paramQuest, paramPlayer);
	}

	@Override
	protected void perform(final CommandCall call) {
		final CommandSender sender = call.getSender();
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			// get quests
			final UserInfo info = new UserInfo(target);
			new UserOperator(info) {
				@Override
				protected void process(QCUser user) {
					// reset allO
					if (paramAll.has(call)) {
						if (!paramAll.ensureAuthorization(call)) {
							return;
						}
						// no quests
						if (user.getQuestHistory().isEmpty()) {
							QCLocale.MSG_QUESTCREATOR_NOTCOMPLETEDQUEST.send(sender, "{player}", target.getName());
							return;
						}
						// clear all
						user.clearQuestHistory();
						QCLocale.MSG_QUESTCREATOR_RESETALL.send(sender, "{player}", target.getName());
						QCLocale.MSG_QUESTCREATOR_RESETALLBY.send(target, "{player}", sender.getName());
					}
					// reset
					else {
						final boolean self = sender.getName().equalsIgnoreCase(target.getName());
						// specified model
						Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
						if (model != null) {
							// reset
							QCUser.get(target).removeQuestHistory(model.getId(), true);
							String modelName = model.getName(target.getPlayer());
							QCLocale.MSG_QUESTCREATOR_RESETQUEST.send(sender, "{player}", target.getName(), "{quest}", modelName);
							if (!self) QCLocale.MSG_QUESTCREATOR_RESETQUESTBY.send(target, "{player}", sender.getName(), "{quest}", modelName);
						}
					}
				}
			}.operate();
		}
	}

}
