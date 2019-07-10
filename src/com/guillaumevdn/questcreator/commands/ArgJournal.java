package com.guillaumevdn.questcreator.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;

public class ArgJournal extends CommandArgument {

	private static final Param paramReset = new Param(Utils.asList("reset"), null, QCPerm.QUESTCREATOR_COMMAND_JOURNAL_RESET, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_JOURNAL_RESET_OTHERS, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	public ArgJournal() {
		super(QuestCreator.inst(), Utils.asList("journal", "j"), "toggle your quest journal", QCPerm.QUESTCREATOR_COMMAND_JOURNAL, false, paramReset, paramPlayer, paramSilent);
	}

	@Override
	public void perform(CommandCall call) {
		// journal is disabled
		if (QuestCreator.inst().getJournalUtils() == null || QuestCreator.inst().getJournalUtils().getQuestJournalHotbarSlot() < 0 || QuestCreator.inst().getJournalUtils().getQuestJournalHotbarSlot() > 8) {
			return;
		}
		// get target
		CommandSender sender = call.getSender();
		final Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			final boolean self = sender.getName().equalsIgnoreCase(target.getName());
			final boolean silent = paramSilent.has(call);
			// reset
			if (paramReset.has(call)) {
				// reset
				QCUser user = QCUser.get(target);
				user.clearJournal();
				// update journal
				if (target.isOnline() && user.isJournalToggle()) {
					QuestCreator.inst().getJournalUtils().give(target.getPlayer());
				}
				// messages
				QCLocale.MSG_QUESTCREATOR_JOURNALRESET.send(sender, "{player}", target.getName());
				if (!self && !silent) QCLocale.MSG_QUESTCREATOR_JOURNALRESETBY.send(target, "{player}", sender.getName(), "{quest}");
			}
			// toggle
			else if (call.ensureSenderIsPlayer()) {
				QCUser user = QCUser.get(target);
				user.setJournalToggle(!user.isJournalToggle());
				if (user.isJournalToggle()) {
					if (!QuestCreator.inst().getJournalUtils().has(target)) {
						QuestCreator.inst().getJournalUtils().give(target);
					}
				} else {
					if (QuestCreator.inst().getJournalUtils().has(target)) {
						QuestCreator.inst().getJournalUtils().remove(target);
					}
				}
				if (silent ? self : true) (user.isJournalToggle() ? QCLocale.MSG_QUESTCREATOR_JOURNALTOGGLEON : QCLocale.MSG_QUESTCREATOR_JOURNALTOGGLEOFF).send(target);
				if (!self)  (user.isJournalToggle() ? QCLocale.MSG_QUESTCREATOR_JOURNALTOGGLEONSENDER : QCLocale.MSG_QUESTCREATOR_JOURNALTOGGLEOFFSENDER).send(sender, "{player}", target.getName());
			}
		}
	}
}
