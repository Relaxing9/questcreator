package be.pyrrh4.questcreator.commands;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.command.Param;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.StartCause;
import be.pyrrh4.questcreator.module.gui.QGui;

public class ArgMenu extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_MENU_OTHERS, true, false);
	private static final Param paramMenu = new Param(Utils.asList("menu", "m"), "name", QCPerm.QUESTCREATOR_COMMAND_MENU_SPECIFIC, true, false);

	public ArgMenu() {
		super(QuestCreator.inst(), Utils.asList("menu", "see"), "open the quests menu", QCPerm.QUESTCREATOR_COMMAND_MENU, true, paramPlayer, paramMenu);
	}

	@Override
	public void perform(CommandCall call) {
		Player sender = call.getSenderAsPlayer();
		Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			boolean self = sender.getName().equalsIgnoreCase(target.getName());
			String id = paramMenu.has(call) ? paramMenu.getString(call) : QuestCreator.inst().getConfiguration().getString("main_gui", "main_gui");
			if (id != null) {
				// open
				QGui gui = QuestCreator.inst().getModuleManager().getGui(id);
				if (gui == null) {
					QuestCreator.inst().messageError(sender, "Could not find any gui with id '" + id + "'.");
					QuestCreator.inst().warning("Trying to open GUI " + id + " but doesn't exist (from command, sender " + sender.getName() + " " + (!self ? ", target " + target.getName() : "") + ")");
				} else {
					gui.build(sender, StartCause.COMMAND).open(sender);
				}
			}
		}
	}

}
