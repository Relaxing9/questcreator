package com.guillaumevdn.questcreator.commands;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.gui.QueueManagementGUI;

public class ArgQueue extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_QUEUE_OTHERS, false, false);

	public ArgQueue() {
		super(QuestCreator.inst(), Utils.asList("stop", "cancel"), "cancel a quest", QCPerm.QUESTCREATOR_COMMAND_QUEUE, true, paramPlayer);
	}

	@Override
	protected void perform(final CommandCall call) {
		// get target
		OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			new QueueManagementGUI(new UserInfo(target), QCLocale.MISC_QUESTCREATOR_QUEUESGUINAME.getLine(), call.getSenderAsPlayer()).open(call.getSenderAsPlayer());
		}
	}

}
