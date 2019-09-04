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
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.quest.QuestAwaiting;

public class ArgStart extends CommandArgument {

	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, true);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_START_OTHERS, false, false);
	private static final Param paramOnline = new Param(Utils.asList("online"), null, QCPerm.QUESTCREATOR_COMMAND_START_ONLINE, false, false);

	public ArgStart() {
		super(QuestCreator.inst(), Utils.asList("start", "begin", "follow"), "start a new quest", QCPerm.QUESTCREATOR_COMMAND_START, false, paramQuest, paramPlayer);
	}

	@Override
	public void perform(CommandCall call) {
		// first start
		if (paramQuest.has(call)) {
			CommandSender sender = call.getSender();
			Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
			// invalid model
			if (model == null) {
				return;
			}
			// online players
			if (paramOnline.has(call)) {
				for (Player target : Utils.getOnlinePlayers()) {
					// attempt start
					boolean self = sender.getName().equalsIgnoreCase(target.getName());
					QuestCreator.inst().getQuestManager().startOrAwait(model, self ? StartCause.COMMAND : StartCause.COMMAND_ADMIN, target, Utils.asList(target), false, false, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true);
				}
			}
			// target
			else {
				Player target = paramPlayer.getPlayer(call, true);
				if (target != null) {
					// attempt start
					boolean self = sender.getName().equalsIgnoreCase(target.getName());
					QuestCreator.inst().getQuestManager().startOrAwait(model, self ? StartCause.COMMAND : StartCause.COMMAND_ADMIN, target, Utils.asList(target), false, false, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true);
				}
			}
		}
		// confirm
		else {
			if (call.ensureSenderIsPlayer()) {
				Player sender = call.getSenderAsPlayer();
				QuestAwaiting awaiting = QuestCreator.inst().getQuestManager().getAwaitingQuest(sender);
				// no awaiting quest
				if (awaiting == null) {
					QCLocale.MSG_QUESTCREATOR_NOCOOP.send(sender);
					return;
				}
				// no permission
				if (!awaiting.getLeader().equals(sender)) {
					QCLocale.MSG_QUESTCREATOR_ONLYLEADERSTART.send(sender, "{quest}", awaiting.getModel().getName(sender));
					return;
				}
				// not enough players
				Integer min = awaiting.getModel().getMinPlayers(sender);
				if (min == null || awaiting.getPlayersCount() < min) {
					QCLocale.MSG_QUESTCREATOR_NOTENOUGHCOOP.send(sender, "{quest}", awaiting.getModel().getName(sender));
					return;
				}
				// start
				QuestCreator.inst().getQuestManager().startQuest(awaiting, true, awaiting.hasAlreadyQueued(), true, true, true, true, true, true, true, true, true, true, true, true, true, true, true);
			}
		}
	}

}
