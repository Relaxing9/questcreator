package com.guillaumevdn.questcreator.commands;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.messenger.MessageSpecial;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.quest.QuestAwaiting;

public class ArgInvite extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", null, true, true);

	public ArgInvite() {
		super(QuestCreator.inst(), Utils.asList("invite", "inv"), "invite a player in your coop quest", QCPerm.QUESTCREATOR_COMMAND_INVITE, true, paramPlayer);
	}

	@Override
	public void perform(CommandCall call) {
		// no awaiting quest
		Player player = call.getSenderAsPlayer();
		QuestAwaiting awaiting = QuestCreator.inst().getQuestManager().getAwaitingQuestWhereLeader(player);
		if (awaiting == null) {
			QCLocale.MSG_QUESTCREATOR_NOCOOP.send(player);
			return;
		}
		// unknown target
		Player target = paramPlayer.getPlayer(call, false);
		if (target != null) {
			// already in quest
			if (awaiting.isPlayer(target)) {
				QCLocale.MSG_QUESTCREATOR_COOPQUESTALREADY.send(player, "{quest}", awaiting.getModel().getName(target));
				return;
			}
			// send join message
			MessageSpecial special = new MessageSpecial();
			List<String> lines = QCLocale.MSG_QUESTCREATOR_COOPREQUEST.getLines("{player}", player.getDisplayName(), "{quest}", awaiting.getModel().getName(target));
			special.newJComp(lines.get(0)).build(special);
			special.newJComp(QCLocale.MISC_QUESTCREATOR_JOINCLICKCHAT.getLine()).addHoverText(lines.get(1)).addCommandExecutor("/questcreator system -a:coopAccept -p:" + target.getName() + " -l:" + player.getName()).build(special);
			special.send(target);
			QCLocale.MSG_QUESTCREATOR_COOPREQUESTSELF.send(player, "{quest}", awaiting.getModel().getName(target));
		}
	}

}
