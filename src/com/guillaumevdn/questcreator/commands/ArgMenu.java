package com.guillaumevdn.questcreator.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.messenger.Messenger;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.gui.QGui;

public class ArgMenu extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_MENU_OTHERS, false, false);
	private static final Param paramMenu = new Param(Utils.asList("menu", "m"), "name", QCPerm.QUESTCREATOR_COMMAND_MENU_SPECIFIC, false, false);

	public ArgMenu() {
		super(QuestCreator.inst(), Utils.asList("menu", "see"), "open the quests menu", QCPerm.QUESTCREATOR_COMMAND_MENU, false, paramPlayer, paramMenu);
	}

	@Override
	public void perform(CommandCall call) {
		CommandSender sender = call.getSenderAsPlayer();
		Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			boolean self = sender.getName().equalsIgnoreCase(target.getName());
			String id = paramMenu.has(call) ? paramMenu.getString(call) : QuestCreator.inst().getConfiguration().getString("gui.main_gui", "gui.main_gui");
			if (id != null) {
				// open
				QGui gui = QuestCreator.inst().getModuleManager().getGui(id);
				if (gui == null) {
					Messenger.send(sender, Messenger.Level.SEVERE_ERROR, "QuestCreator", "Could not find any gui with id '" + id + "'.");
					QuestCreator.inst().warning("Trying to open GUI " + id + " but doesn't exist (from command, sender " + sender.getName() + " " + (!self ? ", target " + target.getName() : "") + ")");
				} else {
					gui.build(target, StartCause.COMMAND).open(target);
				}
			}
		}
	}

}
