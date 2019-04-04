package be.guillaumevdn.questcreator.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCPerm;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.module.StartCause;
import be.guillaumevdn.questcreator.module.gui.QGui;
import be.guillaumevdn.gcore.lib.command.CommandArgument;
import be.guillaumevdn.gcore.lib.command.CommandCall;
import be.guillaumevdn.gcore.lib.command.Param;
import be.guillaumevdn.gcore.lib.messenger.Messenger;
import be.guillaumevdn.gcore.lib.util.Utils;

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
			String id = paramMenu.has(call) ? paramMenu.getString(call) : QuestCreator.inst().getConfiguration().getString("main_gui", "main_gui");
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
