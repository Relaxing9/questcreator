package be.pyrrh4.questcreator.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.command.Param;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.StartCause;
import be.pyrrh4.questcreator.module.model.Model;
import be.pyrrh4.questcreator.quest.QuestAwaiting;

public class ArgStart extends CommandArgument {

	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, true);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_START_OTHERS, false, false);

	public ArgStart() {
		super(QuestCreator.inst(), Utils.asList("start", "begin", "follow"), "start a new quest", QCPerm.QUESTCREATOR_COMMAND_START, false, paramQuest, paramPlayer);
	}

	@Override
	public void perform(CommandCall call) {
		// first start
		if (paramQuest.has(call)) {
			CommandSender sender = call.getSender();
			Player target = paramPlayer.getPlayer(call, true);
			Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
			if (target != null && model != null) {
				boolean self = sender.getName().equalsIgnoreCase(target.getName());
				// attempt start
				QuestCreator.inst().getQuestManager().attemptQuestAwaiting(model, self ? StartCause.COMMAND : StartCause.COMMAND_ADMIN, target, null);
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
				awaiting.start(true);
			}
		}
	}

}
