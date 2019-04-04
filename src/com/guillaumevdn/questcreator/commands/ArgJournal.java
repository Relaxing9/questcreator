package com.guillaumevdn.questcreator.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgJournal extends CommandArgument {

	private static final Param paramReset = new Param(Utils.asList("reset"), null, QCPerm.QUESTCREATOR_COMMAND_JOURNAL_RESET, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_JOURNAL_RESET_OTHERS, false, false);

	public ArgJournal() {
		super(QuestCreator.inst(), Utils.asList("journal", "j"), "toggle your quest journal", QCPerm.QUESTCREATOR_COMMAND_JOURNAL, false, paramReset, paramPlayer);
	}

	@Override
	public void perform(CommandCall call) {
		CommandSender sender = call.getSender();
		// reset
		if (paramReset.has(call)) {
			final Player target = paramPlayer.getPlayer(call, true);
			if (target != null) {
				final boolean self = sender.getName().equalsIgnoreCase(target.getName());
				// reset
				QCUser user = QCUser.get(target);
				user.clearJournal();
				// update journal
				if (target.isOnline() && user.isJournalToggle()) {
					QuestCreator.inst().getJournalUtils().give(target.getPlayer());
				}
				// messages
				QCLocale.MSG_QUESTCREATOR_JOURNALRESET.send(sender, "{player}", target.getName());
				if (!self) QCLocale.MSG_QUESTCREATOR_JOURNALRESETBY.send(target, "{player}", sender.getName(), "{quest}");
			}
		}
		// toggle
		else if (call.ensureSenderIsPlayer()) {
			Player player = (Player) sender;
			QCUser user = QCUser.get(player);
			user.setJournalToggle(!user.isJournalToggle());
			if (user.isJournalToggle()) {
				if (!QuestCreator.inst().getJournalUtils().has(player)) {
					QuestCreator.inst().getJournalUtils().give(player);
				}
			} else {
				if (QuestCreator.inst().getJournalUtils().has(player)) {
					QuestCreator.inst().getJournalUtils().remove(player);
				}
			}
			(user.isJournalToggle() ? QCLocale.MSG_QUESTCREATOR_JOURNALTOGGLEON : QCLocale.MSG_QUESTCREATOR_JOURNALTOGGLEOFF).send(player);
		}
	}
}
