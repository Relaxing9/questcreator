package be.guillaumevdn.questcreator.commands;

import org.bukkit.Bukkit;

import be.guillaumevdn.questcreator.QCPerm;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.gcore.lib.command.CommandCall;
import be.guillaumevdn.gcore.lib.command.CommandRoot;
import be.guillaumevdn.gcore.lib.util.Utils;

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
