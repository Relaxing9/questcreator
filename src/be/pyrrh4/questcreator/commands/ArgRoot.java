package be.pyrrh4.questcreator.commands;

import org.bukkit.Bukkit;

import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.command.CommandRoot;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;

public class ArgRoot extends CommandRoot {

	public ArgRoot() {
		super(QuestCreator.inst(), Utils.asList("qc", "quests", "quest", "questcreator"), "root command", null, false);
	}

	@Override
	protected void perform(CommandCall call) {
		if (!call.senderIsPlayer() || !QCPerm.QUESTCREATOR_COMMAND_MENU.has(call.getSender())) {
			super.perform(call);
		} else {
			Bukkit.dispatchCommand(call.getSender(), "questcreator menu");
		}
	}

}
