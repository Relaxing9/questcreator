package be.pyrrh4.questcreator.commands;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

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
import be.pyrrh4.questcreator.module.StartCause;
import be.pyrrh4.questcreator.module.StopCause;
import be.pyrrh4.questcreator.module.gui.ModelSelectGUI;
import be.pyrrh4.questcreator.module.model.Branch;
import be.pyrrh4.questcreator.module.model.Model;
import be.pyrrh4.questcreator.module.object.QObject;
import be.pyrrh4.questcreator.util.FollowedObjectData;
import be.pyrrh4.questcreator.util.QuestHistoryElement;

public class ArgSetcompleted extends CommandArgument {

	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_SETCOMPLETED_OTHERS, false, false);
	private static final Param paramAmount = new Param(Utils.asList("amount", "am", "a"), "amount", null, false, false);

	public ArgSetcompleted() {
		super(QuestCreator.inst(), Utils.asList("setcompleted", "setcompl"), "mark a quest as completed", QCPerm.QUESTCREATOR_COMMAND_SETCOMPLETED, false, paramQuest, paramPlayer, paramAmount);
	}

	@Override
	protected void perform(CommandCall call) {
		final CommandSender sender = call.getSender();
		final Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			final boolean self = sender.getName().equalsIgnoreCase(target.getName());
			// specified model
			if (paramQuest.has(call)) {
				Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
				int amount = paramAmount.has(call) ? paramAmount.getInt(call) : 1;
				if (model != null && amount != Integer.MIN_VALUE) {
					set(sender, target, self, amount, model);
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
				// invalid amount
				final int amount = paramAmount.has(call) ? paramAmount.getInt(call) : 1;
				if (amount == Integer.MIN_VALUE) {
					return;
				}
				// open quest selector
				if (call.ensureSenderIsPlayer()) {
					new ModelSelectGUI(target, QuestCreator.inst().getModuleManager().getModels().values(), StartCause.COMMAND_ADMIN) {
						@Override
						public void onSelect(Model model) {
							set(sender, target, self, amount, model);
						}
					}.open(call.getSenderAsPlayer());
				}
			}
		}
	}

	private void set(CommandSender sender, Player target, boolean self, int amount, Model model) {
		// reset
		QCUser user = QCUser.get(target);
		user.removeQuestHistory(model.getId(), false);
		// set
		List<FollowedObjectData> followedPath = new ArrayList<FollowedObjectData>();
		for (Branch branch : model.getBranches().getElements().values()) {
			for (QObject object : branch.getObjects().getElements().values()) {
				followedPath.add(new FollowedObjectData(branch.getId(), object.getId(), null));
			}
		}
		long now = System.currentTimeMillis();
		for (int i = 0; i < amount; ++i) {
			user.addQuestHistory(new QuestHistoryElement(UUID.randomUUID(), model.getId(), followedPath, now, now, now, StartCause.COMMAND_ADMIN, StopCause.END_SUCCESS));
		}
		QCLocale.MSG_QUESTCREATOR_SETCOMPLETEDQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target), "{amount}", amount, "{plural}", Utils.getPlural(amount));
		if (!self) QCLocale.MSG_QUESTCREATOR_SETCOMPLETEDQUESTBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target), "{amount}", amount, "{plural}", Utils.getPlural(amount));
	}

}
