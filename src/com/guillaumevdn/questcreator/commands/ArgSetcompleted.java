package com.guillaumevdn.questcreator.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.model.Branch;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.util.FollowedObjectData;
import com.guillaumevdn.questcreator.util.QuestHistoryElement;
import com.guillaumevdn.questcreator.util.UserOperator;

public class ArgSetcompleted extends CommandArgument {

	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_SETCOMPLETED_OTHERS, false, false);
	private static final Param paramAmount = new Param(Utils.asList("amount", "am", "a"), "amount", null, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	public ArgSetcompleted() {
		super(QuestCreator.inst(), Utils.asList("setcompleted", "setcompl"), "mark a quest as completed", QCPerm.QUESTCREATOR_COMMAND_SETCOMPLETED, false, paramQuest, paramPlayer, paramAmount, paramSilent);
	}

	@Override
	protected void perform(final CommandCall call) {
		final CommandSender sender = call.getSender();
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			final boolean silent = paramSilent.has(call);
			final boolean self = sender.getName().equalsIgnoreCase(target.getName());
			// get quests
			final UserInfo info = new UserInfo(target);
			new UserOperator(info) {
				@Override
				protected void process(QCUser user) {
					// specified model
					Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
					int amount = paramAmount.has(call) ? paramAmount.getInt(call) : 1;
					if (model != null && amount != Integer.MIN_VALUE) {
						set(sender, user, target, self, silent, amount, model);
					}
				}
			}.operate();
		}
	}

	private void set(CommandSender sender, QCUser user, OfflinePlayer target, boolean self, boolean silent, int amount, Model model) {
		// reset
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
			user.addQuestHistory(new QuestHistoryElement(UUID.randomUUID(), model.getId(), followedPath, now, now, now, 0L, StartCause.COMMAND_ADMIN, StopCause.END_SUCCESS), false);
		}
		user.pushAsync();
		String modelName = model.getName(target.getPlayer());
		QCLocale.MSG_QUESTCREATOR_SETCOMPLETEDQUEST.send(sender, "{player}", target.getName(), "{quest}", modelName, "{amount}", amount, "{plural}", Utils.getPlural(amount));
		if (!self && !silent) QCLocale.MSG_QUESTCREATOR_SETCOMPLETEDQUESTBY.send(target, "{player}", sender.getName(), "{quest}", modelName, "{amount}", amount, "{plural}", Utils.getPlural(amount));
	}

}
