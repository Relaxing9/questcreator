package be.pyrrh4.questcreator.commands;

import java.util.LinkedList;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.command.Param;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.module.gui.CompletedQuestSelectorGUI;
import be.pyrrh4.questcreator.module.model.Model;

public class ArgReset extends CommandArgument {

	private static final Param paramAll = new Param(Utils.asList("all"), null, QCPerm.QUESTCREATOR_COMMAND_RESET_ALL, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_RESET_OTHERS, false, false);

	static {
		paramAll.setIncompatibleWith(paramQuest);
		paramQuest.setIncompatibleWith(paramAll);
	}

	public ArgReset() {
		super(QuestCreator.inst(), Utils.asList("reset"), "reset the quest history", QCPerm.QUESTCREATOR_COMMAND_RESET, false, paramAll, paramQuest, paramPlayer);
	}

	@Override
	protected void perform(CommandCall call) {
		final CommandSender sender = call.getSender();
		// reset all
		if (paramAll.has(call)) {
			if (!paramAll.ensureAuthorization(call)) {
				return;
			}
			final Player target = paramPlayer.getPlayer(call, true);
			if (target != null) {
				// no quests
				QCUser data = QCUser.get(target);
				if (data.getQuestHistory().isEmpty()) {
					QCLocale.MSG_QUESTCREATOR_NOTCOMPLETEDQUEST.send(sender, "{player}", target.getName());
					return;
				}
				// clear all
				data.clearQuestHistory();
				QCLocale.MSG_QUESTCREATOR_RESETALL.send(sender, "{player}", target.getName());
				QCLocale.MSG_QUESTCREATOR_RESETALLBY.send(target, "{player}", sender.getName());
			}
		}
		// reset
		else {
			final Player target = paramPlayer.getPlayer(call, true);
			if (target != null) {
				final boolean self = sender.getName().equalsIgnoreCase(target.getName());
				// specified model
				if (paramQuest.has(call)) {
					Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
					if (model != null) {
						// reset
						QCUser.get(target).removeQuestHistory(model.getId(), true);
						QCLocale.MSG_QUESTCREATOR_RESETQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target));
						if (!self) QCLocale.MSG_QUESTCREATOR_RESETQUESTBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target));
					}
				}
				// must select a quest in the GUI
				else {
					final QCUser data =QCUser.get(target);
					LinkedList<String> historyModelsIds = data.getQuestHistoryModelsIds();
					// no quests
					if (historyModelsIds.isEmpty()) {
						QCLocale.MSG_QUESTCREATOR_NOTCOMPLETEDQUEST.send(sender, "{player}", target.getName());
						return;
					}
					// open quest selector
					if (call.ensureSenderIsPlayer()) {
						new CompletedQuestSelectorGUI(target, QCLocale.GUI_QUESTCREATOR_RESETSELECTNAME.getLine("{player}", target.getName())) {
							@Override
							public void onSelect(String modelId) {
								data.removeQuestHistory(modelId, true);
								Model model = QuestCreator.inst().getModuleManager().getModel(modelId);
								QCLocale.MSG_QUESTCREATOR_RESETQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target));
								if (!self) QCLocale.MSG_QUESTCREATOR_RESETQUESTBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target));
							}
						}.open(call.getSenderAsPlayer());
					}
				}
			}
		}
	}

}
