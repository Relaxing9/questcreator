package com.guillaumevdn.questcreator.commands;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.model.Model;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.messenger.MessageSpecial;
import com.guillaumevdn.gcore.lib.messenger.Messenger;
import com.guillaumevdn.gcore.lib.messenger.Messenger.Level;
import com.guillaumevdn.gcore.lib.util.Utils;

public class ArgList extends CommandArgument {

	public ArgList() {
		super(QuestCreator.inst(), Utils.asList("list", "l"), "shows a list of quests", QCPerm.QUESTCREATOR_COMMAND_LIST, false);
	}

	@Override
	public void perform(CommandCall call) {
		// TODO : locale for this
		// player
		CommandSender sender = call.getSender();
		if (sender instanceof Player) {
			Player player = (Player) sender;
			Messenger.send(player, Level.NORMAL_TITLE, "Quests", "Available quests :");
			// no quests
			if (QuestCreator.inst().getModuleManager().getModels().isEmpty()) {
				Messenger.send(player, Level.NORMAL_INFO, "  ", "No available quests.");
			}
			// has quests
			else {
				for (Model model : QuestCreator.inst().getModuleManager().getModels().values()) {
					MessageSpecial special = new MessageSpecial();
					special.newJComp("§2  >> §a" + model.getName(player) + " ").build(special);
					List<String> description = model.getDescription(player);
					if (description != null && !description.isEmpty()) {
						String[] desc = new String[description.size()];
						for (int i = 0; i < description.size(); i++) {
							desc[i] = "§7" + description.get(i);
						}
						special.newJComp("§7[description]").addHoverText(desc).build(special);
					}
					special.newJComp(" ").build(special);
					special.newJComp("§7§l[start]").addCommandExecutor("/questcreator start -quest:" + model.getId()).addHoverText("§aStart the quest").build(special);
					special.send(player);
				}
			}
		}
		// not a player
		else {
			Messenger.send(sender, Level.NORMAL_TITLE, "Quests", "Available quests :");
			// no quests
			if (QuestCreator.inst().getModuleManager().getModels().isEmpty()) {
				Messenger.send(sender, Level.NORMAL_INFO, "  ", "No available quests.");
			}
			// has quests
			else {
				for (Model model : QuestCreator.inst().getModuleManager().getModels().values()) {
					sender.sendMessage("§2  >> §7" + model.getName(null) + " §a(/quests start " + model.getId() + ")");
				}
			}
		}
	}

}
